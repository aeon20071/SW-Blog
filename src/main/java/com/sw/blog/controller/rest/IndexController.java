package com.sw.blog.controller.rest;

import com.sw.blog.entity.SWBlogPostCategory;
import com.sw.blog.service.SWBlogPostCategoryService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.util.PageQueryUtil;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class IndexController {

    @Resource
    private SWBlogPostCategoryService swBlogPostCategoryService;

    @Resource
    private SWBlogPostService swBlogPostService;

    @Resource
    private SWBlogSiteConfigService siteConfigService;

    @GetMapping({"", "/", "/index", "/index.html"})
    public String indexPage(HttpServletRequest request,
                            @RequestParam(value = "categoryId", required = false) Long categoryId,
                            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                            @RequestParam(value = "keyword", required = false) String keyword,
                            @RequestParam(value = "period", required = false) String period,
                            @RequestParam(value = "orderBy", required = false) String orderBy) {
        // v3.2.0 每次访问首页触发一次定时发布检查（轻量，把到点文章转为已发布）
        swBlogPostService.publishScheduledPosts();
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }

        //第一步：将分类数据封装到request域中
        request.setAttribute("swBlogPostCategories", swBlogPostCategories);

        //第二步：将近期热议的帖子数据封装到request域中
        request.setAttribute("hotTopicSWBlogPostList", swBlogPostService.getHotTopicSWBlogPostList());
        request.setAttribute("allTitle",swBlogPostService.getAllTitle());
        //封装参数
        Map params = new HashMap();
        params.put("page", page);
        params.put("limit", 12);//默认每页12条
        //帖子类别
        if (categoryId != null && categoryId > 0) {
            request.setAttribute("categoryId", categoryId);
            params.put("categoryId", categoryId);
        }
        //搜索关键字
        if (StringUtils.hasLength(keyword)) {
            request.setAttribute("keyword", keyword);
            params.put("keyword", keyword);
        }
        //时间周期 (周榜、月榜、全部)
        if (StringUtils.hasLength(period)) {
            request.setAttribute("period", period);
            params.put("period", period);
        }
        //排序（按照阅读量或者时间排序）
        if (StringUtils.hasLength(orderBy)) {
            request.setAttribute("orderBy", orderBy);
            params.put("orderBy", orderBy);
        }
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        //第三步：将帖子列表数据封装到request域中
        request.setAttribute("pageResult", swBlogPostService.getSWBlogPostPageForIndex(pageUtil));
        return "index";
    }
}

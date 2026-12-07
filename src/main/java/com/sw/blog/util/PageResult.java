package com.sw.blog.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * 分页工具类
 *
 * @author 13
 * @qq交流群 719099151
 * @email 2449207463@qq.com
 * @link https://github.com/aeon20071/SW-Blog
 */
public class PageResult implements Serializable {

    //总记录数
    private int totalCount;
    //每页记录数
    private int pageSize;
    //总页数
    private int totalPage;
    //当前页数
    private int currPage;
    //列表数据
    private List<?> list;
    //渲染用的页码序列（含省略号占位）
    private List<PageItem> pageItems;

    /**
     * 分页
     *
     * @param list       列表数据
     * @param totalCount 总记录数
     * @param pageSize   每页记录数
     * @param currPage   当前页数
     */
    public PageResult(List<?> list, int totalCount, int pageSize, int currPage) {
        this.list = list;
        this.totalCount = totalCount;
        this.pageSize = pageSize;
        this.currPage = currPage;
        this.totalPage = (int) Math.ceil((double) totalCount / pageSize);
        this.pageItems = buildPageItems(this.totalPage, this.currPage);
    }

    /**
     * 构建分页条渲染项：总页数较少时全量展示；页数较多时保留首页、尾页与当前页邻近页，
     * 中间缺口用省略号占位。
     */
    private List<PageItem> buildPageItems(int totalPage, int currPage) {
        List<PageItem> items = new ArrayList<>();
        if (totalPage <= 0) {
            return items;
        }
        int curr = Math.max(1, Math.min(currPage, totalPage));
        if (totalPage <= 7) {
            for (int i = 1; i <= totalPage; i++) {
                items.add(new PageItem(false, i));
            }
            return items;
        }
        Set<Integer> pages = new TreeSet<>();
        pages.add(1);
        pages.add(totalPage);
        for (int p = curr - 1; p <= curr + 1; p++) {
            if (p >= 1 && p <= totalPage) {
                pages.add(p);
            }
        }
        Integer prev = null;
        for (Integer p : pages) {
            if (prev != null && p - prev > 1) {
                items.add(new PageItem(true, 0));
            }
            items.add(new PageItem(false, p));
            prev = p;
        }
        return items;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public int getCurrPage() {
        return currPage;
    }

    public void setCurrPage(int currPage) {
        this.currPage = currPage;
    }

    public List<?> getList() {
        return list;
    }

    public void setList(List<?> list) {
        this.list = list;
    }

    public List<PageItem> getPageItems() {
        return pageItems;
    }

    public void setPageItems(List<PageItem> pageItems) {
        this.pageItems = pageItems;
    }

    /**
     * 分页条单个渲染项：要么是真实页码，要么是省略号占位。
     */
    public static class PageItem implements Serializable {
        private boolean ellipsis;
        private int page;

        public PageItem(boolean ellipsis, int page) {
            this.ellipsis = ellipsis;
            this.page = page;
        }

        public boolean isEllipsis() {
            return ellipsis;
        }

        public int getPage() {
            return page;
        }
    }
}

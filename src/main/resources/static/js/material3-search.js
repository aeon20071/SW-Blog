/*!
 * SW-Blog · 全站搜索对话框（M3 Basic dialog）
 * ---------------------------------------------------------------------------
 * 绑定顶栏分类条里的 #openSearchDialog；页面不存在该按钮时静默跳过。
 */
(function (window, document) {
    'use strict';

    function init() {
        var openBtn = document.getElementById('openSearchDialog');
        if (!openBtn || openBtn.dataset.md3Bound === '1' || !window.MD3) { return; }
        openBtn.dataset.md3Bound = '1';
        openBtn.addEventListener('click', function () {
            MD3.dialog({
                icon: 'primary',
                title: '搜索文章',
                message: '输入关键词，多个词用空格分隔可组合搜索。',
                compact: false,
                cancelValue: null,
                field: {label: '关键词', placeholder: '开始键入…', type: 'search'},
                actions: [
                    {label: '取消', value: null, variant: 'is-text'},
                    {label: '搜索', value: '__ok__', variant: 'is-filled'}
                ]
            }).then(function (keyword) {
                if (keyword === null || keyword === undefined) { return; }
                var value = String(keyword).trim();
                if (!value) { MD3.toast('请输入关键词'); return; }
                window.location.href = '/search?keyword=' + encodeURIComponent(value);
            });
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})(window, document);

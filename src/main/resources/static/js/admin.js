/*!
 * SW-Blog · Admin console interactions
 * ---------------------------------------------------------------------------
 * - 侧边栏折叠 / 展开：图标栏 ↔ 完整导航，状态保存在本机浏览器
 * - 仅作用于后台 .admin-shell，不触碰前台与表单业务逻辑
 */
(function (window, document) {
    'use strict';

    var KEY = 'adminSideCollapsed';
    var ICON_COLLAPSE = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M15.41 7.41 14 6l-6 6 6 6 1.41-1.41L10.83 12z"/></svg>';
    var ICON_EXPAND = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M10.59 7.41 12 6l6 6-6 6-1.41-1.41L13.17 12z"/></svg>';

    function init() {
        var shell = document.querySelector('.admin-shell');
        var btn = document.getElementById('adminSideToggle');
        if (!shell || !btn) { return; }

        function apply(collapsed) {
            shell.classList.toggle('is-collapsed', collapsed);
            btn.setAttribute('aria-expanded', String(!collapsed));
            btn.setAttribute('aria-label', collapsed ? '展开侧边栏' : '折叠侧边栏');
            btn.innerHTML = collapsed ? ICON_EXPAND : ICON_COLLAPSE;
        }

        var stored = false;
        try { stored = window.localStorage.getItem(KEY) === '1'; } catch (e) { /* 隐私模式忽略 */ }
        apply(stored);

        btn.addEventListener('click', function () {
            var collapsed = !shell.classList.contains('is-collapsed');
            try { window.localStorage.setItem(KEY, collapsed ? '1' : '0'); } catch (e) { /* 忽略 */ }
            apply(collapsed);
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})(window, document);

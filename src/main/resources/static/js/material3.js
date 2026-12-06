/*!
 * SW-Blog · Material Design 3 interactions
 * ---------------------------------------------------------------------------
 * - 主题切换 UI：app bar icon button（或错误页/后台登录页的 FAB）+ M3 bottom sheet
 * - 明暗三态（浅色 / 深色 / 跟随系统）与 5 组 Material You 动态配色
 * - state layer ripple、卡片入场、top app bar 滚动 elevation、主题平滑过渡
 * - 尊重 prefers-reduced-motion；不触碰任何表单与业务逻辑
 */
(function (window, document) {
    'use strict';

    var Theme = window.MD3Theme;
    var reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    var ICON_PALETTE = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3a9 9 0 0 0 0 18c1.1 0 2-.9 2-2 0-.5-.2-1-.5-1.3-.3-.4-.5-.8-.5-1.2 0-1.1.9-2 2-2h1.6A4.4 4.4 0 0 0 21 10.1C21 6.2 17 3 12 3Zm-5.5 9a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3Zm3-4a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3Zm5 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3Zm3.5 4a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3Z"/></svg>';
    var ICON_CLOSE = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M18.3 5.7 12 12l6.3 6.3-1.4 1.4L10.6 13.4 6.3 19.7 4.9 18.3 11.2 12 4.9 5.7l1.4-1.4L12 10.6l4.9-6.3z"/></svg>';

    function make(tag, cls, html) {
        var el = document.createElement(tag);
        if (cls) { el.className = cls; }
        if (html !== undefined) { el.innerHTML = html; }
        return el;
    }

    /* ------------------------------------------------------------------
     * Theme switcher sheet
     * ------------------------------------------------------------------ */
    function buildSheet() {
        var sheet = make('aside', 'md3-sheet');
        sheet.id = 'md3-theme-sheet';
        sheet.setAttribute('role', 'dialog');
        sheet.setAttribute('aria-label', '外观设置');
        sheet.setAttribute('aria-hidden', 'true');
        sheet.dataset.open = 'false';

        var header = make('div', 'md3-sheet-header');
        header.appendChild(make('h2', '', '外观'));
        var close = make('button', 'md3-icon-btn', ICON_CLOSE);
        close.type = 'button';
        close.setAttribute('aria-label', '关闭');
        close.addEventListener('click', function () { setOpen(false); });
        header.appendChild(close);
        sheet.appendChild(header);
        sheet.appendChild(make('p', 'md3-sheet-sub', 'Material Design 3 · 动态配色'));

        sheet.appendChild(make('span', 'md3-sheet-label', '主题模式'));
        var segment = make('div', 'md3-segment');
        segment.setAttribute('role', 'group');
        segment.setAttribute('aria-label', '主题模式');
        [
            {id: 'light', label: '浅色'},
            {id: 'dark', label: '深色'},
            {id: 'system', label: '跟随系统'}
        ].forEach(function (item) {
            var b = make('button', '', item.label);
            b.type = 'button';
            b.dataset.md3Scheme = item.id;
            b.setAttribute('aria-pressed', 'false');
            b.addEventListener('click', function () {
                if (Theme) { Theme.setScheme(item.id); }
                syncUI();
            });
            segment.appendChild(b);
        });
        sheet.appendChild(segment);

        sheet.appendChild(make('span', 'md3-sheet-label', '配色方案'));
        var swatches = make('div', 'md3-swatches');
        var palettes = Theme ? Theme.palettes : [{id: 'violet', name: '经典紫', seed: '#6750A4'}];
        palettes.forEach(function (p) {
            var b = make('button', 'md3-swatch');
            b.type = 'button';
            b.style.setProperty('--swatch', p.seed);
            b.dataset.md3Palette = p.id;
            b.title = p.name;
            b.setAttribute('aria-label', p.name);
            b.setAttribute('aria-pressed', 'false');
            b.addEventListener('click', function () {
                if (Theme) { Theme.setPalette(p.id); }
                syncUI();
            });
            swatches.appendChild(b);
        });
        sheet.appendChild(swatches);
        var currentName = make('div', 'md3-palette-name');
        currentName.id = 'md3-palette-name';
        sheet.appendChild(currentName);

        var foot = make('div', 'md3-sheet-foot',
            '配色按 M3 tonal palette 规则从种子色实时生成，偏好保存在本机浏览器。');
        sheet.appendChild(foot);
        document.body.appendChild(sheet);
        return sheet;
    }

    function mountTrigger(sheet) {
        var front = document.querySelector('.fly-header .fly-nav-user');
        var admin = document.querySelector('.navbar-static-top');
        var trigger;

        if (front) {
            trigger = make('button', 'md3-icon-btn md3-theme-trigger', ICON_PALETTE);
            trigger.type = 'button';
            var wrap = make('li', 'md3-theme-nav-item');
            wrap.style.cssText = 'line-height:1;list-style:none;';
            wrap.appendChild(trigger);
            front.appendChild(wrap);
            sheet.classList.add('is-top');
        } else if (admin) {
            trigger = make('button', 'md3-icon-btn md3-theme-trigger', ICON_PALETTE);
            trigger.type = 'button';
            admin.appendChild(trigger);
            sheet.classList.add('is-top');
        } else {
            trigger = make('button', 'md3-fab md3-theme-trigger', ICON_PALETTE);
            trigger.type = 'button';
            document.body.appendChild(trigger);
        }
        trigger.setAttribute('aria-label', '外观与配色设置');
        trigger.setAttribute('aria-haspopup', 'dialog');
        trigger.setAttribute('aria-controls', sheet.id);
        trigger.setAttribute('aria-expanded', 'false');
        return trigger;
    }

    var sheet, trigger;

    function setOpen(open) {
        if (!sheet || !trigger) { return; }
        sheet.dataset.open = open ? 'true' : 'false';
        sheet.setAttribute('aria-hidden', open ? 'false' : 'true');
        trigger.setAttribute('aria-expanded', open ? 'true' : 'false');
        if (open) {
            var first = sheet.querySelector('.md3-segment button[aria-pressed="true"]') ||
                sheet.querySelector('.md3-segment button');
            if (first) { first.focus({preventScroll: true}); }
        }
    }

    function syncUI() {
        if (!Theme || !sheet) { return; }
        var s = Theme.state();
        sheet.querySelectorAll('.md3-segment button').forEach(function (b) {
            b.setAttribute('aria-pressed', b.dataset.md3Scheme === s.mode ? 'true' : 'false');
        });
        sheet.querySelectorAll('.md3-swatch').forEach(function (b) {
            b.setAttribute('aria-pressed', b.dataset.md3Palette === s.palette ? 'true' : 'false');
        });
        var name = document.getElementById('md3-palette-name');
        if (name && Theme.palette) { name.textContent = '当前：' + Theme.palette(s.palette).name; }
    }

    /* ------------------------------------------------------------------
     * Ripple (M3 state layer)
     * ------------------------------------------------------------------ */
    var RIPPLE_TARGETS = '.layui-btn, .btn, .md3-icon-btn, .md3-fab, .md3-swatch, ' +
        '.md3-segment button, .layui-layer-btn a, .laypage-main a, ' +
        '.pagination > li > a, .fly-column ul li a, .fly-filter a';

    function ripple(e) {
        if (reduced || e.button > 0) { return; }
        var target = e.target && e.target.closest ? e.target.closest(RIPPLE_TARGETS) : null;
        if (!target || target.disabled || target.classList.contains('layui-btn-disabled')) { return; }
        var rect = target.getBoundingClientRect();
        if (!rect.width || !rect.height) { return; }
        var cs = getComputedStyle(target);
        if (cs.position === 'static') { target.style.position = 'relative'; }
        if (cs.overflow === 'visible') { target.style.overflow = 'hidden'; }
        var size = Math.max(rect.width, rect.height);
        var dot = make('span', 'md3-ripple');
        dot.style.width = dot.style.height = size + 'px';
        dot.style.left = (e.clientX - rect.left - size / 2) + 'px';
        dot.style.top = (e.clientY - rect.top - size / 2) + 'px';
        target.appendChild(dot);
        window.setTimeout(function () { if (dot.parentNode) { dot.parentNode.removeChild(dot); } }, 520);
    }

    /* ------------------------------------------------------------------
     * Staggered card reveal + app bar scroll elevation
     * ------------------------------------------------------------------ */
    function reveal() {
        if (reduced || !('IntersectionObserver' in window)) { return; }
        var nodes = Array.prototype.slice.call(document.querySelectorAll(
            '.fly-panel:not(.fly-column), .ibox, .panel.padder-v.item, .middle-box.loginscreen, .md3-auth-card'
        )).slice(0, 24);
        var list = nodes.filter(function (el) {
            return !nodes.some(function (other) { return other !== el && other.contains(el); });
        });
        if (!list.length) { return; }
        list.forEach(function (el, i) {
            el.classList.add('md3-reveal');
            el.style.setProperty('--md3-delay', Math.min(i * 55, 400) + 'ms');
        });
        var io = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add('is-visible');
                    io.unobserve(entry.target);
                }
            });
        }, {rootMargin: '0px 0px -32px 0px', threshold: .04});
        list.forEach(function (el) { io.observe(el); });
        /* 兜底：观察器未及时触发时也不要留下不可见内容 */
        window.setTimeout(function () {
            list.forEach(function (el) { el.classList.add('is-visible'); });
        }, 1600);
    }

    function scrollElevation() {
        var bar = document.querySelector('.fly-header') || document.querySelector('.navbar-static-top');
        if (!bar) { return; }
        var ticking = false;
        var update = function () {
            bar.classList.toggle('md3-elevated', window.scrollY > 8);
            ticking = false;
        };
        window.addEventListener('scroll', function () {
            if (!ticking) { ticking = true; window.requestAnimationFrame(update); }
        }, {passive: true});
        update();
    }

    /* ------------------------------------------------------------------
     * Wire everything up
     * ------------------------------------------------------------------ */
    function init() {
        if (document.getElementById('md3-theme-sheet')) { return; }
        sheet = buildSheet();
        trigger = mountTrigger(sheet);
        syncUI();

        trigger.addEventListener('click', function () {
            setOpen(sheet.dataset.open !== 'true');
        });
        document.addEventListener('pointerdown', function (e) {
            if (sheet.dataset.open === 'true' &&
                !sheet.contains(e.target) && !trigger.contains(e.target)) { setOpen(false); }
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && sheet.dataset.open === 'true') { setOpen(false); trigger.focus(); }
        });
        document.addEventListener('pointerdown', ripple);

        /* 主题变化时平滑过渡颜色，并同步分段按钮/色点状态 */
        var timer;
        /* MD3Theme 在 window 上派发事件，必须监听 window（自定义事件默认不冒泡到 document） */
        window.addEventListener(Theme ? Theme.event : 'md3:themechange', function () {
            syncUI();
            if (reduced) { return; }
            var root = document.documentElement;
            root.classList.add('md3-theme-changing');
            window.clearTimeout(timer);
            timer = window.setTimeout(function () { root.classList.remove('md3-theme-changing'); }, 320);
        });

        reveal();
        scrollElevation();

        /* ?md3ui=theme 可直接打开外观面板，便于分享/调试 */
        try {
            if (new URLSearchParams(window.location.search).get('md3ui') === 'theme') {
                window.setTimeout(function () { setOpen(true); }, 120);
            }
        } catch (e) { /* 忽略 */ }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})(window, document);

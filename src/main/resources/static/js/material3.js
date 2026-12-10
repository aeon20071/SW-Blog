/*!
 * SW-Blog · Material Design 3 交互
 * ---------------------------------------------------------------------------
 * - 外观面板（bottom/side sheet）：明暗三态 + 5 组 Material You 动态配色
 * - M3 菜单（.md3-menu-anchor + [data-md3-menu-toggle]）：点击展开、ESC/外部关闭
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
     * 外观面板（side sheet）
     * ------------------------------------------------------------------ */
    function buildSheet(anchor) {
        var sheet = make('aside', 'md3-sheet md3-sheet--drop');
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

        sheet.appendChild(make('div', 'md3-sheet-foot',
            '配色按 M3 tonal palette 规则从种子色实时生成，偏好保存在本机浏览器。'));
        if (anchor) { anchor.appendChild(sheet); } else { document.body.appendChild(sheet); }
        return sheet;
    }

    function mountTrigger(sheet) {
        var slot = document.querySelector('[data-md3-theme-slot]');
        var trigger;
        if (slot) {
            trigger = make('button', 'md3-icon-btn md3-theme-trigger', ICON_PALETTE);
            trigger.type = 'button';
            slot.appendChild(trigger);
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
    var langPanel, langToggle;

    /* 三个下拉面板互斥：打开其中一个时关闭另外两个 */
    function broadcastCloseSheets(exceptId) {
        document.dispatchEvent(new CustomEvent('md3:close-drop-sheets', {
            detail: {except: exceptId}
        }));
    }

    function setOpen(open) {
        if (!sheet || !trigger) { return; }
        sheet.dataset.open = open ? 'true' : 'false';
        sheet.setAttribute('aria-hidden', open ? 'false' : 'true');
        trigger.setAttribute('aria-expanded', open ? 'true' : 'false');
        if (open) {
            broadcastCloseSheets(sheet.id);
            var first = sheet.querySelector('.md3-segment button[aria-pressed="true"]') ||
                sheet.querySelector('.md3-segment button');
            if (first) { first.focus({preventScroll: true}); }
        }
    }

    /* ------------------------------------------------------------------
     * 语言面板（与外观 / 通知共用 MD3 sheet 形态）
     * ------------------------------------------------------------------ */
    function setLangOpen(open) {
        if (!langPanel || !langToggle) { return; }
        langPanel.dataset.open = open ? 'true' : 'false';
        langPanel.setAttribute('aria-hidden', open ? 'false' : 'true');
        langToggle.setAttribute('aria-expanded', open ? 'true' : 'false');
        if (open) {
            broadcastCloseSheets(langPanel.id);
            var first = langPanel.querySelector('.md3-lang-item');
            if (first) { first.focus({preventScroll: true}); }
        }
    }

    function initLangSheet() {
        langPanel = document.getElementById('md3-lang-panel');
        langToggle = document.querySelector('[data-md3-sheet-toggle][aria-controls="md3-lang-panel"]');
        if (!langPanel || !langToggle) { return; }
        langPanel.dataset.open = 'false';
        langToggle.setAttribute('aria-expanded', 'false');
        langToggle.addEventListener('click', function (e) {
            e.stopPropagation();
            setLangOpen(langPanel.dataset.open !== 'true');
        });
        var close = langPanel.querySelector('[data-md3-sheet-close]');
        if (close) {
            close.addEventListener('click', function () {
                setLangOpen(false);
                langToggle.focus();
            });
        }
        langPanel.addEventListener('click', function (e) {
            if (e.target.closest('a')) { setLangOpen(false); }
        });
        document.addEventListener('md3:close-drop-sheets', function (e) {
            if (!e.detail || e.detail.except !== langPanel.id) { setLangOpen(false); }
        });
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
     * M3 菜单
     * ------------------------------------------------------------------ */
    var openMenu = null;

    function closeMenu(restoreFocus) {
        if (!openMenu) { return; }
        openMenu.menu.dataset.open = 'false';
        openMenu.toggle.setAttribute('aria-expanded', 'false');
        if (restoreFocus) { openMenu.toggle.focus(); }
        openMenu = null;
    }

    function initMenus() {
        var anchors = document.querySelectorAll('.md3-menu-anchor');
        Array.prototype.forEach.call(anchors, function (anchor) {
            var toggle = anchor.querySelector('[data-md3-menu-toggle]');
            var menu = anchor.querySelector('.md3-menu');
            if (!toggle || !menu) { return; }
            menu.dataset.open = 'false';
            toggle.setAttribute('aria-expanded', 'false');
            toggle.setAttribute('aria-haspopup', 'menu');

            toggle.addEventListener('click', function (e) {
                e.stopPropagation();
                var isOpen = menu.dataset.open === 'true';
                closeMenu(false);
                if (!isOpen) {
                    menu.dataset.open = 'true';
                    toggle.setAttribute('aria-expanded', 'true');
                    openMenu = {menu: menu, toggle: toggle, anchor: anchor};
                }
            });

            menu.addEventListener('click', function (e) {
                if (e.target.closest('a, button')) { closeMenu(false); }
            });
        });
    }

    /* ------------------------------------------------------------------
     * Ripple (M3 state layer)
     * ------------------------------------------------------------------ */
    var RIPPLE_TARGETS = '.md3-btn, .md3-icon-btn, .md3-fab, .md3-chip, .md3-tab, ' +
        '.md3-swatch, .md3-segment > button, .md3-pager-item, .md3-action-btn, ' +
        '.md3-appbar-link, .md3-appbar-user, .md3-menu-item';

    function ripple(e) {
        if (reduced || e.button > 0) { return; }
        var target = e.target && e.target.closest ? e.target.closest(RIPPLE_TARGETS) : null;
        if (!target || target.disabled) { return; }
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
        window.setTimeout(function () {
            if (dot.parentNode) { dot.parentNode.removeChild(dot); }
        }, 520);
    }

    /* ------------------------------------------------------------------
     * 入场动画 + app bar 滚动 elevation
     * ------------------------------------------------------------------ */
    function reveal() {
        if (reduced || !('IntersectionObserver' in window)) { return; }
        var nodes = Array.prototype.slice.call(document.querySelectorAll(
            '.md3-card, .admin-card, .md3-sidecard, .md3-user-card, .md3-auth, .md3-error-card'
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
        var bar = document.querySelector('.md3-appbar');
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
     * Tab 指示条滑动
     * 注入一个绝对定位的指示条，跟随激活 tab 的位置与宽度做 transform 过渡。
     * ------------------------------------------------------------------ */
    function tabIndicators() {
        var bars = Array.prototype.slice.call(document.querySelectorAll('.md3-tabs'));
        bars.forEach(function (bar) {
            if (bar.querySelector('.md3-tabs-indicator')) { return; }
            var ind = document.createElement('span');
            ind.className = 'md3-tabs-indicator';
            bar.appendChild(ind);
            var first = true;
            var place = function () {
                var active = bar.querySelector('.md3-tab.is-active');
                if (!active) { ind.style.opacity = '0'; return; }
                ind.style.opacity = '1';
                var barRect = bar.getBoundingClientRect();
                var r = active.getBoundingClientRect();
                var inset = Math.min(16, r.width / 4);
                ind.style.width = Math.max(0, r.width - inset * 2) + 'px';
                ind.style.transform = 'translateX(' + (r.left - barRect.left + bar.scrollLeft + inset) + 'px)';
                /* 首次定位不做过渡，避免从 0 滑过来 */
                if (first) {
                    first = false;
                    ind.style.transition = 'none';
                    void ind.offsetWidth;
                    ind.style.transition = '';
                }
            };
            place();
            bar.addEventListener('click', function (e) {
                if (!e.target.closest('.md3-tab')) { return; }
                window.requestAnimationFrame(function () {
                    window.requestAnimationFrame(place);
                });
            });
            if ('ResizeObserver' in window) {
                new ResizeObserver(place).observe(bar);
            }
            window.addEventListener('resize', place);
            window.setTimeout(place, 300);
        });
    }

    /* ------------------------------------------------------------------
     * 列表项交错入场（staggered list）
     * 给列表容器加 .md3-stagger，进入视口时逐项上浮淡入。
     * ------------------------------------------------------------------ */
    function staggerLists() {
        if (reduced || !('IntersectionObserver' in window)) { return; }
        var groups = Array.prototype.slice.call(document.querySelectorAll(
            '.md3-post-list, .md3-side-list, .md3-related-list, .md3-revision-list, ' +
            '.md3-user-list, .md3-comment-list, .md3-notice-list, .admin-stats, .admin-quick-grid'
        ));
        if (!groups.length) { return; }
        var io = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (!entry.isIntersecting) { return; }
                entry.target.classList.add('is-visible');
                io.unobserve(entry.target);
            });
        }, {rootMargin: '0px 0px -24px 0px', threshold: .04});
        groups.forEach(function (g) {
            var kids = Array.prototype.slice.call(g.children);
            if (!kids.length) { return; }
            g.classList.add('md3-stagger');
            kids.forEach(function (kid, i) {
                kid.style.setProperty('--md3-delay', Math.min(i * 40, 320) + 'ms');
            });
            io.observe(g);
        });
        /* 兜底：不要因为观察器没触发而留下不可见内容 */
        window.setTimeout(function () {
            groups.forEach(function (g) { g.classList.add('is-visible'); });
        }, 1800);
    }

    /* ------------------------------------------------------------------
     * 页面切换过渡
     * 多页应用每次导航都是新文档，这里在首屏渲染后做一次整页淡入。
     * ------------------------------------------------------------------ */
    function pageEnter() {
        if (reduced) { return; }
        var main = document.querySelector('main');
        if (!main || main.classList.contains('md3-page-enter')) { return; }
        main.classList.add('md3-page-enter');
        window.setTimeout(function () { main.classList.remove('md3-page-enter'); }, 420);
    }

    /* ------------------------------------------------------------------
     * 容器变换（container transform）：卡片 → 详情的共享元素过渡
     * 点击带 data-md3-ct 的链接时记录源卡片几何到 sessionStorage，
     * 目标页读取后让目标容器从源位置展开。
     * ------------------------------------------------------------------ */
    var CT_KEY = 'md3-ct';
    function containerTransform() {
        var target = document.querySelector('[data-md3-ct-target]');
        if (target && !reduced) {
            try {
                var raw = window.sessionStorage.getItem(CT_KEY);
                window.sessionStorage.removeItem(CT_KEY);
                if (raw) {
                    var s = JSON.parse(raw);
                    if (Date.now() - s.t < 3000) {
                        var r = target.getBoundingClientRect();
                        target.style.setProperty('--md3-ct-x', (s.x - r.left) + 'px');
                        target.style.setProperty('--md3-ct-y', (s.y - r.top) + 'px');
                        target.style.setProperty('--md3-ct-sx', Math.max(.2, s.w / r.width).toFixed(3));
                        target.style.setProperty('--md3-ct-sy', Math.max(.2, s.h / r.height).toFixed(3));
                        target.classList.add('md3-ct-target');
                    }
                }
            } catch (err) { /* 忽略 */ }
        }
        if (reduced) { return; }
        document.addEventListener('click', function (e) {
            var link = e.target.closest('a[data-md3-ct]');
            if (!link || e.defaultPrevented || e.metaKey || e.ctrlKey || e.shiftKey) { return; }
            var card = link.closest('.md3-card, .md3-post-item, .admin-card');
            if (!card) { return; }
            try {
                var b = card.getBoundingClientRect();
                window.sessionStorage.setItem(CT_KEY, JSON.stringify({
                    x: Math.round(b.left), y: Math.round(b.top + window.scrollY),
                    w: Math.round(b.width), h: Math.round(b.height), t: Date.now()
                }));
            } catch (err) { /* 忽略 */ }
        });
    }

    /* ------------------------------------------------------------------
     * 点赞 / 关注 / 收藏微交互
     * 监听带 data-md3-count 的计数节点，数值变化时触发跳动动画；
     * 按钮 aria-pressed 切换时触发 .md3-pop。
     * ------------------------------------------------------------------ */
    function microInteractions() {
        if (reduced) { return; }
        var bump = function (el) {
            el.classList.remove('md3-count-bump');
            void el.offsetWidth;
            el.classList.add('md3-count-bump');
        };
        var watch = function (el) {
            var last = (el.textContent || '').trim();
            new MutationObserver(function () {
                var now = (el.textContent || '').trim();
                if (now !== last) { last = now; bump(el); }
            }).observe(el, {childList: true, characterData: true, subtree: true});
        };
        document.querySelectorAll('[data-md3-count]').forEach(watch);

        document.addEventListener('click', function (e) {
            var btn = e.target.closest('.md3-action-btn, [data-md3-pop]');
            if (!btn) { return; }
            btn.classList.remove('md3-pop');
            void btn.offsetWidth;
            btn.classList.add('md3-pop');
        });
    }

    /* ------------------------------------------------------------------
     * Filled text field 浮动标签
     * 有值或聚焦时给 .md3-field 加 .is-floated，让标签上移缩小。
     * CSS 里的 :has(:focus) 只覆盖聚焦态，:placeholder-shown 在部分控件
     * （select / datetime-local）上不可靠，所以这里统一用 JS 判定。
     * ------------------------------------------------------------------ */
    function floatLabels(root) {
        var fields = Array.prototype.slice.call(
            (root || document).querySelectorAll('.md3-field')
        );
        fields.forEach(function (field) {
            var control = field.querySelector('input, textarea, select');
            if (!control) { return; }
            var sync = function () {
                var type = (control.type || '').toLowerCase();
                /* 日期时间类控件空值时浏览器仍会画原生占位（----/--/--），必须让标签上浮避开 */
                var alwaysFloated = type === 'checkbox' || type === 'radio' || type === 'file' ||
                    type === 'date' || type === 'datetime-local' || type === 'month' ||
                    type === 'week' || type === 'time' || control.tagName === 'SELECT';
                var has = alwaysFloated ? true : String(control.value || '').length > 0;
                field.classList.toggle('is-floated', has || document.activeElement === control);
            };
            ['input', 'change', 'focus', 'blur'].forEach(function (evt) {
                control.addEventListener(evt, sync);
            });
            sync();
        });
    }

    /* ------------------------------------------------------------------
     * 返回顶部 FAB
     * 滚动超过一屏后以 scale + fade 入场；点击平滑滚回顶部。
     * 尊重 prefers-reduced-motion（退化为瞬时滚动）。
     * ------------------------------------------------------------------ */
    var ICON_TOP = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 4 4 12h5v8h6v-8h5L12 4Z"/></svg>';
    function backToTop() {
        if (document.querySelector('.md3-back-top')) { return; }
        var btn = make('button', 'md3-fab md3-back-top', ICON_TOP);
        btn.type = 'button';
        btn.setAttribute('aria-label', '回到顶部');
        btn.setAttribute('title', '回到顶部');
        btn.tabIndex = -1;
        document.body.appendChild(btn);

        btn.addEventListener('click', function () {
            window.scrollTo({top: 0, behavior: reduced ? 'auto' : 'smooth'});
            /* 焦点回到文档顶部，避免键盘用户焦点仍停在按钮上 */
            var main = document.querySelector('main');
            if (main) {
                main.setAttribute('tabindex', '-1');
                main.focus({preventScroll: true});
            }
        });

        var ticking = false;
        var update = function () {
            var show = window.scrollY > Math.max(320, window.innerHeight * 0.6);
            btn.classList.toggle('is-visible', show);
            /* 隐藏时不参与 Tab 序列 */
            btn.tabIndex = show ? 0 : -1;
            ticking = false;
        };
        window.addEventListener('scroll', function () {
            if (!ticking) { ticking = true; window.requestAnimationFrame(update); }
        }, {passive: true});
        update();
    }

    /* ------------------------------------------------------------------
     * 启动
     * ------------------------------------------------------------------ */
    function init() {
        if (document.getElementById('md3-theme-sheet')) { return; }
        var slot = document.querySelector('[data-md3-theme-slot]');
        var anchor = slot && slot.parentNode.classList.contains('md3-menu-anchor') ? slot.parentNode : null;
        sheet = buildSheet(anchor);
        trigger = mountTrigger(sheet);
        syncUI();
        initMenus();
        initLangSheet();

        trigger.addEventListener('click', function (e) {
            e.stopPropagation();
            setOpen(sheet.dataset.open !== 'true');
        });
        document.addEventListener('md3:close-drop-sheets', function (e) {
            if (!e.detail || e.detail.except !== sheet.id) { setOpen(false); }
        });
        document.addEventListener('pointerdown', function (e) {
            if (sheet.dataset.open === 'true' &&
                !sheet.contains(e.target) && !trigger.contains(e.target)) { setOpen(false); }
            if (langPanel && langPanel.dataset.open === 'true' &&
                !langPanel.contains(e.target) && !langToggle.contains(e.target)) { setLangOpen(false); }
            if (openMenu && !openMenu.anchor.contains(e.target)) { closeMenu(false); }
        });
        document.addEventListener('keydown', function (e) {
            if (e.key !== 'Escape') { return; }
            if (openMenu) { closeMenu(true); return; }
            if (langPanel && langPanel.dataset.open === 'true') {
                setLangOpen(false);
                langToggle.focus();
                return;
            }
            if (sheet.dataset.open === 'true') { setOpen(false); trigger.focus(); }
        });
        document.addEventListener('pointerdown', ripple);

        /* 主题变化时平滑过渡颜色，并同步分段按钮/色点状态 */
        var timer;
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
        tabIndicators();
        staggerLists();
        pageEnter();
        containerTransform();
        microInteractions();
        floatLabels();
        backToTop();

        /* ?md3ui=theme 可直接打开外观面板，便于分享/调试 */
        try {
            if (new URLSearchParams(window.location.search).get('md3ui') === 'theme') {
                window.setTimeout(function () { setOpen(true); }, 120);
            }
        } catch (err) { /* 忽略 */ }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

    /* 供动态插入的表单（弹窗）补做浮动标签初始化 */
    window.MD3 = window.MD3 || {};
    window.MD3.floatLabels = floatLabels;
})(window, document);

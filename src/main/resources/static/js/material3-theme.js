/*!
 * SW-Blog · Material Design 3 theme boot
 * ---------------------------------------------------------------------------
 * 同步执行于 <head>：读取用户偏好 → 解析明暗 → 生成动态配色 → 写入 CSS
 * 自定义属性，避免首屏闪白/闪黑。主交互脚本 material3.js 通过
 * window.MD3Theme 调用本模块。
 *
 * violet = M3 baseline 官方色板（由 material3.css 的 :root /
 * [data-md-scheme=dark] 提供，不写内联变量）；其余 seed 色按 M3 tonal
 * palette 规则（primary / secondary / tertiary / neutral / neutral-variant
 * 五组调色板，light 40/90/10，dark 80/30/90）实时派生，即 Material You
 * 动态配色。
 */
(function (window, document) {
    'use strict';

    var ROOT = document.documentElement;
    var STORE_SCHEME = 'swblog.md3.scheme';
    var STORE_PALETTE = 'swblog.md3.palette';
    var EVENT = 'md3:themechange';

    var PALETTES = [
        {id: 'violet', name: '经典紫', seed: '#6750A4'},
        {id: 'ocean', name: '深海蓝', seed: '#0061A4'},
        {id: 'teal', name: '松石绿', seed: '#006B5D'},
        {id: 'rose', name: '玫瑰红', seed: '#984061'},
        {id: 'amber', name: '暖阳橙', seed: '#8B5000'}
    ];

    /* CSS 变量清单：动态配色只覆盖这些角色，派生 token 由 CSS var() 自动跟随 */
    var ROLE_KEYS = [
        '--md-primary', '--md-on-primary', '--md-primary-container', '--md-on-primary-container',
        '--md-secondary', '--md-on-secondary', '--md-secondary-container', '--md-on-secondary-container',
        '--md-tertiary', '--md-on-tertiary', '--md-tertiary-container', '--md-on-tertiary-container',
        '--md-error', '--md-on-error', '--md-error-container', '--md-on-error-container',
        '--md-background', '--md-on-background', '--md-surface', '--md-on-surface',
        '--md-surface-variant', '--md-on-surface-variant', '--md-outline', '--md-outline-variant',
        '--md-surface-container-lowest', '--md-surface-container-low', '--md-surface-container',
        '--md-surface-container-high', '--md-surface-container-highest',
        '--md-inverse-surface', '--md-inverse-on-surface', '--md-inverse-primary',
        '--md-primary-fixed', '--md-primary-fixed-dim', '--md-on-primary-fixed', '--md-on-primary-fixed-variant',
        '--md-secondary-fixed', '--md-secondary-fixed-dim', '--md-on-secondary-fixed', '--md-on-secondary-fixed-variant',
        '--md-tertiary-fixed', '--md-tertiary-fixed-dim', '--md-on-tertiary-fixed', '--md-on-tertiary-fixed-variant',
        '--md-state-hover', '--md-state-focus', '--md-state-pressed', '--md-state-dragged', '--md-state-on-primary'
    ];

    function clamp(v, a, b) { return Math.max(a, Math.min(b, v)); }

    function hexToHsl(hex) {
        var h = hex.replace('#', '');
        if (h.length === 3) { h = h[0] + h[0] + h[1] + h[1] + h[2] + h[2]; }
        var r = parseInt(h.slice(0, 2), 16) / 255,
            g = parseInt(h.slice(2, 4), 16) / 255,
            b = parseInt(h.slice(4, 6), 16) / 255;
        var max = Math.max(r, g, b), min = Math.min(r, g, b), d = max - min;
        var l = (max + min) / 2, s = 0, hue = 0;
        if (d !== 0) {
            s = d / (1 - Math.abs(2 * l - 1));
            if (max === r) { hue = ((g - b) / d) % 6; }
            else if (max === g) { hue = (b - r) / d + 2; }
            else { hue = (r - g) / d + 4; }
            hue *= 60;
            if (hue < 0) { hue += 360; }
        }
        return {h: hue, s: s, l: l};
    }

    function hslToHex(h, s, l) {
        h = ((h % 360) + 360) % 360;
        s = clamp(s, 0, 1);
        l = clamp(l, 0, 1);
        var c = (1 - Math.abs(2 * l - 1)) * s;
        var x = c * (1 - Math.abs((h / 60) % 2 - 1));
        var m = l - c / 2;
        var r = 0, g = 0, b = 0;
        if (h < 60) { r = c; g = x; }
        else if (h < 120) { r = x; g = c; }
        else if (h < 180) { g = c; b = x; }
        else if (h < 240) { g = x; b = c; }
        else if (h < 300) { r = x; b = c; }
        else { r = c; b = x; }
        var to = function (v) {
            var n = Math.round((v + m) * 255);
            return ('0' + clamp(n, 0, 255).toString(16)).slice(-2);
        };
        return '#' + (to(r) + to(g) + to(b)).toUpperCase();
    }

    /* HCT tone → HSL 近似：低 tone 更暗、极高/极低 tone 自动降饱和 */
    function tone(h, s, t) {
        var l = Math.pow(clamp(t, 0, 100) / 100, 0.88) * 1.02;
        var sat = s * (0.65 + 0.35 * Math.sin(Math.PI * clamp(l, 0, 1)));
        return hslToHex(h, sat, l);
    }

    function rgba(hex, alpha) {
        var h = hex.replace('#', '');
        return 'rgba(' + parseInt(h.slice(0, 2), 16) + ',' + parseInt(h.slice(2, 4), 16) + ',' +
            parseInt(h.slice(4, 6), 16) + ',' + alpha + ')';
    }

    function buildRoles(seed, scheme) {
        var base = hexToHsl(seed);
        var h = base.h;
        var sp = clamp(base.s * 1.12, .22, .90);
        var ss = Math.max(.09, sp * .36);
        var ht = (h + 60) % 360;
        var st = Math.max(.20, sp * .66);
        var sn = .06, snv = .11;
        var he = 5, se = .74;
        var dark = scheme === 'dark';

        var P = dark
            ? {p: 80, onP: 20, pc: 30, onPc: 90, f: 90, fd: 80, onF: 10, onFv: 30}
            : {p: 40, onP: 100, pc: 90, onPc: 10, f: 90, fd: 80, onF: 10, onFv: 30};
        var E = dark
            ? {p: 80, onP: 20, pc: 30, onPc: 90}
            : {p: 40, onP: 100, pc: 90, onPc: 10};
        /* 暗色阶梯比亮色拉得更开：暗色下相邻 tone 的感知差远小于亮色，
           官方默认的 6/4/10/12/17/22 会让页面底色与卡片底色几乎无法区分。 */
        var N = dark
            ? {bg: 5, on: 90, sv: 30, onSv: 80, ol: 60, olv: 30, lowest: 2, low: 9, normal: 13, high: 18, highest: 24, inv: 90, invOn: 20}
            : {bg: 98, on: 10, sv: 90, onSv: 30, ol: 50, olv: 80, lowest: 100, low: 96, normal: 94, high: 92, highest: 90, inv: 20, invOn: 95};

        var acc = function (hh, sat, o) {
            return {
                p: tone(hh, sat, o.p), onP: tone(hh, sat, o.onP),
                pc: tone(hh, sat, o.pc), onPc: tone(hh, sat, o.onPc),
                f: tone(hh, sat, o.f), fd: tone(hh, sat, o.fd),
                onF: tone(hh, sat, o.onF), onFv: tone(hh, sat, o.onFv)
            };
        };
        var pri = acc(h, sp, P);
        var sec = acc(h, ss, P);
        var ter = acc(ht, st, P);
        var err = acc(he, se, E);

        var onSurface = tone(h, sn, N.on);
        var onPrimary = pri.onP;

        var roles = {};
        roles['--md-primary'] = pri.p;
        roles['--md-on-primary'] = pri.onP;
        roles['--md-primary-container'] = pri.pc;
        roles['--md-on-primary-container'] = pri.onPc;
        roles['--md-secondary'] = sec.p;
        roles['--md-on-secondary'] = sec.onP;
        roles['--md-secondary-container'] = sec.pc;
        roles['--md-on-secondary-container'] = sec.onPc;
        roles['--md-tertiary'] = ter.p;
        roles['--md-on-tertiary'] = ter.onP;
        roles['--md-tertiary-container'] = ter.pc;
        roles['--md-on-tertiary-container'] = ter.onPc;
        roles['--md-error'] = err.p;
        roles['--md-on-error'] = err.onP;
        roles['--md-error-container'] = err.pc;
        roles['--md-on-error-container'] = err.onPc;
        roles['--md-background'] = tone(h, sn, N.bg);
        roles['--md-on-background'] = onSurface;
        roles['--md-surface'] = tone(h, sn, N.bg);
        roles['--md-on-surface'] = onSurface;
        roles['--md-surface-variant'] = tone(h, snv, N.sv);
        roles['--md-on-surface-variant'] = tone(h, snv, N.onSv);
        roles['--md-outline'] = tone(h, snv, N.ol);
        roles['--md-outline-variant'] = tone(h, snv, N.olv);
        roles['--md-surface-container-lowest'] = tone(h, sn, N.lowest);
        roles['--md-surface-container-low'] = tone(h, sn, N.low);
        roles['--md-surface-container'] = tone(h, sn, N.normal);
        roles['--md-surface-container-high'] = tone(h, sn, N.high);
        roles['--md-surface-container-highest'] = tone(h, sn, N.highest);
        roles['--md-inverse-surface'] = tone(h, sn, N.inv);
        roles['--md-inverse-on-surface'] = tone(h, sn, N.invOn);
        roles['--md-inverse-primary'] = tone(h, sp, dark ? 40 : 80);
        roles['--md-primary-fixed'] = pri.f;
        roles['--md-primary-fixed-dim'] = pri.fd;
        roles['--md-on-primary-fixed'] = pri.onF;
        roles['--md-on-primary-fixed-variant'] = pri.onFv;
        roles['--md-secondary-fixed'] = sec.f;
        roles['--md-secondary-fixed-dim'] = sec.fd;
        roles['--md-on-secondary-fixed'] = sec.onF;
        roles['--md-on-secondary-fixed-variant'] = sec.onFv;
        roles['--md-tertiary-fixed'] = ter.f;
        roles['--md-tertiary-fixed-dim'] = ter.fd;
        roles['--md-on-tertiary-fixed'] = ter.onF;
        roles['--md-on-tertiary-fixed-variant'] = ter.onFv;
        roles['--md-state-hover'] = rgba(onSurface, .08);
        roles['--md-state-focus'] = rgba(onSurface, .10);
        roles['--md-state-pressed'] = rgba(onSurface, .12);
        roles['--md-state-dragged'] = rgba(onSurface, .16);
        roles['--md-state-on-primary'] = rgba(onPrimary, .12);
        return roles;
    }

    function store(key, value) {
        try { window.localStorage.setItem(key, value); } catch (e) { /* storage unavailable */ }
    }
    function read(key) {
        try { return window.localStorage.getItem(key); } catch (e) { return null; }
    }
    function systemDark() {
        return !!(window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
    }
    function paletteById(id) {
        for (var i = 0; i < PALETTES.length; i++) { if (PALETTES[i].id === id) { return PALETTES[i]; } }
        return PALETTES[0];
    }

    var state = {
        mode: 'system',                 /* light | dark | system（用户偏好） */
        scheme: 'light',                /* light | dark（实际生效） */
        palette: 'violet'
    };

    /* URL 预览参数：?md3=dark&palette=ocean（读取后从地址栏移除，避免后续切换被覆盖） */
    try {
        var params = new URLSearchParams(window.location.search);
        var qMode = params.get('md3');
        var qPalette = params.get('palette');
        var savedMode = read(STORE_SCHEME);
        var savedPalette = read(STORE_PALETTE);
        state.mode = (qMode && /^(light|dark|system)$/.test(qMode)) ? qMode :
            (/^(light|dark|system)$/.test(savedMode || '') ? savedMode : 'system');
        state.palette = paletteById(qPalette || savedPalette || 'violet').id;
        if (qMode || qPalette) {
            store(STORE_SCHEME, state.mode);
            store(STORE_PALETTE, state.palette);
            if (window.history && window.history.replaceState) {
                params.delete('md3');
                params.delete('palette');
                var qs = params.toString();
                window.history.replaceState(null, '', window.location.pathname + (qs ? '?' + qs : '') + window.location.hash);
            }
        }
    } catch (e) { /* URLSearchParams 不可用时沿用默认值 */ }

    /* 需要在样式表可用后执行：读取最终解析出的 surface / primary token */
    function updateMeta() {
        var root = ROOT;
        var primary = getComputedStyle(root).getPropertyValue('--md-primary').trim();
        if (/^#[0-9a-f]{6}$/i.test(primary)) {
            var delta = hexToHsl(primary).h - hexToHsl('#6750A4').h;
            root.style.setProperty('--md3-captcha-hue', delta.toFixed(1) + 'deg');
        } else {
            root.style.setProperty('--md3-captcha-hue', '0deg');
        }
        var surface = getComputedStyle(root).getPropertyValue('--md-surface').trim() || '#FFFBFE';
        var meta = document.querySelector('meta[name="theme-color"]');
        if (!meta) {
            meta = document.createElement('meta');
            meta.setAttribute('name', 'theme-color');
            document.head.appendChild(meta);
        }
        meta.setAttribute('content', surface);
    }

    function apply(mode, paletteId, persist) {
        state.mode = /^(light|dark|system)$/.test(mode) ? mode : 'system';
        state.palette = paletteById(paletteId).id;
        state.scheme = state.mode === 'system' ? (systemDark() ? 'dark' : 'light') : state.mode;

        var root = ROOT;
        root.dataset.mdScheme = state.scheme;
        root.dataset.mdPalette = state.palette;
        root.dataset.mdMode = state.mode;
        root.style.colorScheme = state.scheme;

        /* violet 使用 CSS 内的官方 baseline 色板，清空内联覆盖 */
        ROLE_KEYS.forEach(function (k) { root.style.removeProperty(k); });
        var pal = paletteById(state.palette);
        if (state.palette !== 'violet') {
            var roles = buildRoles(pal.seed, state.scheme);
            Object.keys(roles).forEach(function (k) { root.style.setProperty(k, roles[k]); });
        }

        updateMeta();

        if (persist) {
            store(STORE_SCHEME, state.mode);
            store(STORE_PALETTE, state.palette);
        }
        window.dispatchEvent(new CustomEvent(EVENT, {
            detail: {mode: state.mode, scheme: state.scheme, palette: state.palette}
        }));
        return state;
    }

    function get(role) {
        var name = String(role || '').replace(/[A-Z]/g, function (m) { return '-' + m.toLowerCase(); });
        return getComputedStyle(ROOT).getPropertyValue('--md-' + name).trim();
    }

    /* 跟随系统：仅在用户选择「跟随系统」时响应 OS 主题变化 */
    if (window.matchMedia && window.matchMedia.addEventListener) {
        window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', function () {
            if (state.mode === 'system') { apply('system', state.palette, false); }
        });
    }

    apply(state.mode, state.palette, false);
    /* 引导脚本先于样式表执行时会读到空的 CSS 变量，样式就绪后补一次 */
    document.addEventListener('DOMContentLoaded', updateMeta);

    window.MD3Theme = {
        palettes: PALETTES,
        event: EVENT,
        state: function () { return {mode: state.mode, scheme: state.scheme, palette: state.palette}; },
        palette: paletteById,
        get: get,
        apply: function (mode, paletteId) { return apply(mode, paletteId, true); },
        setScheme: function (mode) { return apply(mode, state.palette, true); },
        setPalette: function (id) { return apply(state.mode, id, true); },
        toggle: function () { return apply(state.scheme === 'dark' ? 'light' : 'dark', state.palette, true); }
    };
})(window, document);

/*!
 * SW-Blog · Material Design 3 弹窗组件
 * ---------------------------------------------------------------------------
 * 用原生 <dialog> 实现 M3 Basic dialog 与 Snackbar，替代 layui layer 与
 * 原生 alert / confirm / prompt：
 *
 *   MD3.toast('已保存')                       // Snackbar
 *   MD3.alert('请输入标题', {title:'提醒'})    // 单按钮对话框 → Promise
 *   MD3.confirm('确定删除？')                  // 双按钮对话框 → Promise<boolean>
 *   MD3.prompt('举报原因', {multiline:true})   // 带输入框对话框 → Promise<string|null>
 *   MD3.dialog({title, html, actions})        // 自定义对话框 → Promise<value>
 *
 * 声明式确认（替代 onsubmit="return confirm(...)"）：
 *   <form data-md3-confirm="确定删除这条公告吗？">
 *   <a href="..." data-md3-confirm="确定退出？">
 *
 * 所有对话框遵循 M3：28px 圆角、surface-container-high、32% scrim、
 * emphasized 动效、焦点锁定、ESC 取消、按钮为 text button。
 */
(function (window, document) {
    'use strict';

    var ICONS = {
        info: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm1 15h-2v-6h2v6Zm0-8h-2V7h2v2Z"/></svg>',
        error: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm1 15h-2v-2h2v2Zm0-4h-2V7h2v6Z"/></svg>',
        success: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm-1.2 14.6-4.2-4.2 1.4-1.4 2.8 2.8 5.6-5.6 1.4 1.4-7 7Z"/></svg>',
        warning: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M1 21h22L12 2 1 21Zm12-3h-2v-2h2v2Zm0-4h-2v-4h2v4Z"/></svg>',
        close: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M18.3 5.7 12 12l6.3 6.3-1.4 1.4L10.6 13.4 6.3 19.7 4.9 18.3 11.2 12 4.9 5.7l1.4-1.4L12 10.6l4.9-6.3z"/></svg>'
    };

    function make(tag, cls, text) {
        var el = document.createElement(tag);
        if (cls) { el.className = cls; }
        if (text !== undefined && text !== null) { el.textContent = text; }
        return el;
    }

    function button(label, variant) {
        var b = make('button', 'md3-btn ' + (variant || 'is-text'), label);
        b.type = 'button';
        return b;
    }

    /* ------------------------------------------------------------------
     * Snackbar
     * ------------------------------------------------------------------ */
    var host = null;
    function snackbarHost() {
        if (!host || !document.body.contains(host)) {
            host = make('div', 'md3-snackbar-host');
            host.setAttribute('role', 'status');
            host.setAttribute('aria-live', 'polite');
            document.body.appendChild(host);
        }
        return host;
    }

    function toast(message, options) {
        options = options || {};
        if (message === null || message === undefined || message === '') { return; }
        var bar = make('div', 'md3-snackbar');
        bar.appendChild(make('span', '', String(message)));
        if (options.action && options.action.label) {
            var act = make('button', 'md3-snackbar-action', options.action.label);
            act.type = 'button';
            act.addEventListener('click', function () {
                if (typeof options.action.onClick === 'function') { options.action.onClick(); }
                dismiss();
            });
            bar.appendChild(act);
        }
        snackbarHost().appendChild(bar);

        var timer = window.setTimeout(dismiss, options.duration || 3200);
        function dismiss() {
            window.clearTimeout(timer);
            if (!bar.parentNode) { return; }
            bar.classList.add('is-leaving');
            window.setTimeout(function () {
                if (bar.parentNode) { bar.parentNode.removeChild(bar); }
            }, 180);
        }
        return {close: dismiss};
    }

    /* ------------------------------------------------------------------
     * Dialog 基础
     * ------------------------------------------------------------------ */
    var activeDialog = null;

    function openDialog(config) {
        return new Promise(function (resolve) {
            var dlg = make('dialog', 'md3-dialog' + (config.compact ? ' is-compact' : ''));
            dlg.setAttribute('role', 'alertdialog');
            dlg.setAttribute('aria-modal', 'true');

            if (config.icon) {
                var iconWrap = make('div', 'md3-dialog-icon' + (config.icon === 'error' ? ' is-error' : (config.icon === 'primary' ? ' is-primary' : '')));
                iconWrap.innerHTML = ICONS[config.icon] || ICONS.info;
                dlg.appendChild(iconWrap);
            }

            var body = make('div', 'md3-dialog-body' + (config.field ? '' : ' is-plain'));
            var title = make('h2', 'md3-dialog-title', config.title || '');
            title.id = 'md3-dialog-title';
            dlg.appendChild(body);
            body.appendChild(title);
            dlg.setAttribute('aria-labelledby', title.id);

            if (config.message) {
                var text = make('p', 'md3-dialog-text', config.message);
                body.appendChild(text);
            }
            if (config.html) {
                var wrap = make('div', 'md3-dialog-text');
                wrap.innerHTML = config.html;
                body.appendChild(wrap);
            }

            var fieldEl = null;
            if (config.field) {
                var fieldWrap = make('div', 'md3-dialog-field');
                var field = make('div', 'md3-field');
                if (config.field.label) {
                    var lab = make('label', '', config.field.label);
                    lab.setAttribute('for', 'md3-dialog-input');
                    field.appendChild(lab);
                }
                fieldEl = make(config.field.multiline ? 'textarea' : 'input');
                fieldEl.className = 'md3-input';
                fieldEl.id = 'md3-dialog-input';
                if (!config.field.multiline) { fieldEl.type = config.field.type || 'text'; }
                if (config.field.placeholder) { fieldEl.placeholder = config.field.placeholder; }
                if (config.field.value) { fieldEl.value = config.field.value; }
                if (config.field.maxlength) { fieldEl.maxLength = config.field.maxlength; }
                if (config.field.multiline) { fieldEl.rows = 4; }
                field.appendChild(fieldEl);
                fieldWrap.appendChild(field);
                body.appendChild(fieldWrap);
                /* 弹窗是动态节点：等它挂载后让浮动标签初始化（material3.js 暴露） */
                window.setTimeout(function () {
                    if (window.MD3 && typeof window.MD3.floatLabels === 'function') {
                        window.MD3.floatLabels(dlg);
                    }
                }, 0);
            }

            var actions = make('div', 'md3-dialog-actions');
            var done = false;
            function finish(value) {
                if (done) { return; }
                done = true;
                if (typeof dlg.close === 'function' && dlg.open) { dlg.close(); }
                if (dlg.parentNode) { dlg.parentNode.removeChild(dlg); }
                if (activeDialog === dlg) { activeDialog = null; }
                resolve(value);
            }

            (config.actions || []).forEach(function (action) {
                var btn = button(action.label, action.variant);
                btn.addEventListener('click', function () {
                    if (config.field) {
                        finish(fieldEl.value);
                    } else {
                        finish(action.value);
                    }
                });
                actions.appendChild(btn);
            });
            dlg.appendChild(actions);

            dlg.addEventListener('cancel', function (e) {
                e.preventDefault();
                finish(config.cancelValue);
            });
            dlg.addEventListener('close', function () {
                if (!done) { finish(config.cancelValue); }
            });

            document.body.appendChild(dlg);
            activeDialog = dlg;
            if (typeof dlg.showModal === 'function') {
                try { dlg.showModal(); } catch (err) { dlg.setAttribute('open', 'open'); }
            } else {
                dlg.setAttribute('open', 'open');
            }

            window.setTimeout(function () {
                if (fieldEl) { fieldEl.focus(); if (fieldEl.select) { fieldEl.select(); } }
                else {
                    var preferred = dlg.querySelector('.md3-dialog-actions .md3-btn:not(.is-text)') ||
                        dlg.querySelector('.md3-dialog-actions .md3-btn');
                    if (preferred) { preferred.focus(); }
                }
            }, 30);

            if (config.field) {
                fieldEl.addEventListener('keydown', function (e) {
                    if (e.key === 'Enter' && !config.field.multiline) {
                        e.preventDefault();
                        finish(fieldEl.value);
                    }
                });
            }
        });
    }

    /* ------------------------------------------------------------------
     * 语义化封装
     * ------------------------------------------------------------------ */
    function alert(message, options) {
        options = options || {};
        return openDialog({
            icon: options.icon || 'info',
            title: options.title || '提示',
            message: String(message == null ? '' : message),
            compact: options.compact !== false,
            cancelValue: undefined,
            actions: [{label: options.okText || '确定', value: true, variant: 'is-filled'}]
        });
    }

    function confirm(message, options) {
        options = options || {};
        return openDialog({
            icon: options.icon || (options.danger ? 'warning' : 'info'),
            title: options.title || '确认操作',
            message: String(message == null ? '' : message),
            compact: options.compact !== false,
            cancelValue: false,
            actions: [
                {label: options.cancelText || '取消', value: false, variant: 'is-text'},
                {
                    label: options.okText || '确定',
                    value: true,
                    variant: options.danger ? 'is-danger' : 'is-filled'
                }
            ]
        });
    }

    function prompt(message, options) {
        options = options || {};
        return openDialog({
            icon: options.icon || 'info',
            title: options.title || message || '请输入',
            message: options.title ? String(message || '') : '',
            compact: false,
            cancelValue: null,
            field: {
                label: options.label || '',
                multiline: !!options.multiline,
                value: options.value || '',
                placeholder: options.placeholder || '',
                maxlength: options.maxlength || 0,
                type: options.type || 'text'
            },
            actions: [
                {label: options.cancelText || '取消', value: null, variant: 'is-text'},
                {label: options.okText || '确定', value: '__ok__', variant: 'is-filled'}
            ]
        });
    }

    function dialog(config) {
        config = config || {};
        config.cancelValue = config.cancelValue !== undefined ? config.cancelValue : null;
        return openDialog(config);
    }

    /* ------------------------------------------------------------------
     * 声明式确认：data-md3-confirm
     * ------------------------------------------------------------------ */
    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form || form.tagName !== 'FORM') { return; }
        var msg = form.getAttribute('data-md3-confirm');
        if (!msg || form.dataset.md3Confirmed === '1') { return; }
        e.preventDefault();
        confirm(msg, {
            title: form.getAttribute('data-md3-confirm-title') || '确认操作',
            danger: form.getAttribute('data-md3-confirm-danger') !== 'false',
            okText: form.getAttribute('data-md3-confirm-ok') || '确定'
        }).then(function (ok) {
            if (!ok) { return; }
            form.dataset.md3Confirmed = '1';
            if (typeof form.requestSubmit === 'function') { form.requestSubmit(); }
            else { form.submit(); }
        });
    }, true);

    document.addEventListener('click', function (e) {
        var link = e.target && e.target.closest ? e.target.closest('a[data-md3-confirm]') : null;
        if (!link || link.dataset.md3Confirmed === '1') { return; }
        e.preventDefault();
        confirm(link.getAttribute('data-md3-confirm'), {
            title: link.getAttribute('data-md3-confirm-title') || '确认操作',
            danger: link.getAttribute('data-md3-confirm-danger') !== 'false'
        }).then(function (ok) {
            if (!ok) { return; }
            link.dataset.md3Confirmed = '1';
            window.location.href = link.href;
        });
    }, true);

    window.MD3 = {
        toast: toast,
        alert: alert,
        confirm: confirm,
        prompt: prompt,
        dialog: dialog,
        icons: ICONS,
        close: function () {
            if (activeDialog && typeof activeDialog.close === 'function') { activeDialog.close(); }
        }
    };
})(window, document);

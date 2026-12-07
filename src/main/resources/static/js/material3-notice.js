/*!
 * SW-Blog · 站内通知（v2.8.0）
 * ---------------------------------------------------------------------------
 * - 顶栏铃铛 + 未读红点；弹出面板沿用外观 M3 sheet 风格
 * - 列表点击跳转对应帖子 / 评论锚点；支持一键全部已读
 * - 仅在登录态占位节点 #noticeNavItem 存在时初始化
 */
(function (window, document) {
    'use strict';

    var wrap = document.getElementById('noticeNavItem');
    if (!wrap) { return; }

    var ICON_BELL = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22a2.2 2.2 0 0 0 2.2-2.2H9.8A2.2 2.2 0 0 0 12 22Zm6.2-6.8v-4.3c0-3.3-2.1-6-5-6.7V3.6a1.2 1.2 0 1 0-2.4 0v.6c-2.9.7-5 3.4-5 6.7v4.3l-1.7 1.7a1.1 1.1 0 0 0 .8 1.9h13.8a1.1 1.1 0 0 0 .8-1.9l-1.7-1.7Z"/></svg>';
    var ICON_CLOSE = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M18.3 5.7 12 12l6.3 6.3-1.4 1.4L10.6 13.4 6.3 19.7 4.9 18.3 11.2 12 4.9 5.7l1.4-1.4L12 10.6l4.9-6.3z"/></svg>';
    var DEFAULT_AVATAR = '/images/avatar/default.png';

    function make(tag, cls, html) {
        var el = document.createElement(tag);
        if (cls) { el.className = cls; }
        if (html !== undefined) { el.innerHTML = html; }
        return el;
    }

    /* ------------------------------ 触发铃铛 ------------------------------ */
    var btn = make('button', 'md3-icon-btn md3-notice-trigger');
    btn.type = 'button';
    btn.setAttribute('aria-label', '通知');
    btn.setAttribute('aria-haspopup', 'dialog');
    btn.setAttribute('aria-expanded', 'false');
    btn.innerHTML = ICON_BELL + '<span class="md3-notice-badge" hidden></span>';
    wrap.appendChild(btn);
    var badge = btn.querySelector('.md3-notice-badge');

    /* ------------------------------ 弹出面板 ------------------------------ */
    var panel = make('aside', 'md3-sheet is-top md3-notice-panel');
    panel.id = 'md3-notice-panel';
    panel.setAttribute('role', 'dialog');
    panel.setAttribute('aria-label', '通知');
    panel.setAttribute('aria-hidden', 'true');
    panel.dataset.open = 'false';

    var header = make('div', 'md3-sheet-header');
    header.appendChild(make('h2', '', '通知'));
    var closeBtn = make('button', 'md3-icon-btn', ICON_CLOSE);
    closeBtn.type = 'button';
    closeBtn.setAttribute('aria-label', '关闭');
    header.appendChild(closeBtn);
    panel.appendChild(header);

    var toolbar = make('div', 'md3-notice-toolbar');
    var readAllBtn = make('button', 'md3-notice-readall', '全部已读');
    readAllBtn.type = 'button';
    readAllBtn.hidden = true;
    toolbar.appendChild(readAllBtn);
    panel.appendChild(toolbar);

    var listEl = make('div', 'md3-notice-list');
    var emptyEl = make('div', 'md3-notice-empty', '暂无通知');
    panel.appendChild(listEl);
    panel.appendChild(emptyEl);
    document.body.appendChild(panel);

    var loaded = false;

    /* ------------------------------ 数据请求 ------------------------------ */
    function api(url, method) {
        return fetch(url, {
            method: method || 'GET',
            credentials: 'same-origin',
            headers: { 'X-Requested-With': 'XMLHttpRequest' }
        }).then(function (r) { return r.json(); });
    }

    function setBadge(n) {
        n = n || 0;
        if (n > 0) {
            badge.hidden = false;
            badge.textContent = n > 99 ? '99+' : String(n);
        } else {
            badge.hidden = true;
        }
    }

    function refreshCount() {
        api('/notification/unreadCount').then(function (r) {
            if (r && r.resultCode === 200 && r.data) { setBadge(r.data.count); }
        }).catch(function () { /* 静默失败，不影响浏览 */ });
    }

    function escapeHtml(s) {
        return String(s == null ? '' : s).replace(/[&<>"']/g, function (ch) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch];
        });
    }

    function render(items) {
        listEl.innerHTML = '';
        if (!items || !items.length) {
            emptyEl.style.display = '';
            readAllBtn.hidden = true;
            return;
        }
        emptyEl.style.display = 'none';
        var hasUnread = false;
        items.forEach(function (item) {
            var unread = !item.read;
            if (unread) { hasUnread = true; }
            var row = make('a', 'md3-notice-item' + (unread ? ' is-unread' : ''));
            row.href = item.link || '/';
            row.dataset.id = item.id;
            row.dataset.link = item.link || '/';

            var avatar = make('img', 'md3-notice-avatar');
            avatar.src = item.senderHeadImgUrl || DEFAULT_AVATAR;
            avatar.alt = '';
            avatar.onerror = function () { this.src = DEFAULT_AVATAR; };

            var main = make('div', 'md3-notice-main');
            var line = make('div', 'md3-notice-line');
            line.appendChild(make('span', 'md3-notice-name', escapeHtml(item.senderNickName || '系统')));
            line.appendChild(make('span', 'md3-notice-time', escapeHtml(item.time || '')));
            main.appendChild(line);
            main.appendChild(make('div', 'md3-notice-content', escapeHtml(item.content || '')));
            if (item.postTitle) {
                main.appendChild(make('div', 'md3-notice-post', '《' + escapeHtml(item.postTitle) + '》'));
            }
            row.appendChild(avatar);
            row.appendChild(main);
            if (unread) { row.appendChild(make('span', 'md3-notice-dot')); }
            listEl.appendChild(row);
        });
        readAllBtn.hidden = !hasUnread;
    }

    function loadList() {
        api('/notification/list').then(function (r) {
            if (r && r.resultCode === 200) {
                render(r.data);
                loaded = true;
            }
        }).catch(function () {
            listEl.innerHTML = '';
            emptyEl.style.display = '';
        });
    }

    /* ------------------------------ 开合交互 ------------------------------ */
    function setOpen(open) {
        panel.dataset.open = open ? 'true' : 'false';
        panel.setAttribute('aria-hidden', open ? 'false' : 'true');
        btn.setAttribute('aria-expanded', open ? 'true' : 'false');
        if (open && !loaded) { loadList(); }
    }

    btn.addEventListener('click', function () {
        setOpen(panel.dataset.open !== 'true');
    });
    closeBtn.addEventListener('click', function () { setOpen(false); });

    readAllBtn.addEventListener('click', function () {
        api('/notification/readAll', 'POST').then(function (r) {
            if (r && r.resultCode === 200) {
                setBadge(0);
                loadList();
            }
        }).catch(function () {});
    });

    listEl.addEventListener('click', function (e) {
        var item = e.target.closest ? e.target.closest('.md3-notice-item') : null;
        if (!item) { return; }
        e.preventDefault();
        var id = item.dataset.id;
        var link = item.dataset.link || '/';
        if (id) {
            api('/notification/read/' + id, 'POST').then(function () {
                item.classList.remove('is-unread');
                var dot = item.querySelector('.md3-notice-dot');
                if (dot) { dot.remove(); }
                refreshCount();
                window.location.href = link;
            }).catch(function () { window.location.href = link; });
        } else {
            window.location.href = link;
        }
    });

    document.addEventListener('pointerdown', function (e) {
        if (panel.dataset.open === 'true' &&
            !panel.contains(e.target) && !btn.contains(e.target)) {
            setOpen(false);
        }
    });
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && panel.dataset.open === 'true') { setOpen(false); btn.focus(); }
    });

    refreshCount();
})(window, document);

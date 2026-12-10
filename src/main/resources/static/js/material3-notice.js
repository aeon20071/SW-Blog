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
    var panel = make('aside', 'md3-sheet md3-sheet--drop md3-notice-panel');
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
    // v3.4.0：收件箱 / 归档切换与清空归档
    var tabBar = make('div', 'md3-notice-tabs');
    var inboxTab = make('button', 'md3-notice-tab is-active', '收件箱');
    inboxTab.type = 'button';
    inboxTab.dataset.archived = '0';
    var archiveTab = make('button', 'md3-notice-tab', '归档');
    archiveTab.type = 'button';
    archiveTab.dataset.archived = '1';
    tabBar.appendChild(inboxTab);
    tabBar.appendChild(archiveTab);
    toolbar.appendChild(tabBar);
    var clearBtn = make('button', 'md3-notice-clear', '清空归档');
    clearBtn.type = 'button';
    clearBtn.hidden = true;
    toolbar.appendChild(clearBtn);
    panel.appendChild(toolbar);

    var listEl = make('div', 'md3-notice-list');
    var emptyEl = make('div', 'md3-notice-empty', '暂无通知');
    panel.appendChild(listEl);
    panel.appendChild(emptyEl);
    wrap.appendChild(panel);

    var loaded = false;
    var archived = 0;   // 当前查看：0 收件箱 1 归档
    var currentPage = 1;
    var moreBtn = make('button', 'md3-notice-more', '加载更多');
    moreBtn.type = 'button';
    moreBtn.hidden = true;
    listEl.parentNode.insertBefore(moreBtn, emptyEl.nextSibling);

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

    function render(items, append) {
        if (!append) { listEl.innerHTML = ''; }
        if (!items || !items.length) {
            if (!append) { emptyEl.style.display = ''; }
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
            // v3.4.0 归档 / 删除操作按钮
            var ops = make('span', 'md3-notice-ops');
            var archBtn = make('button', 'md3-notice-op', archived === 1 ? '取回' : '归档');
            archBtn.type = 'button';
            archBtn.dataset.op = archived === 1 ? 'unarchive' : 'archive';
            archBtn.dataset.id = item.id;
            var delBtn = make('button', 'md3-notice-op is-danger', '删除');
            delBtn.type = 'button';
            delBtn.dataset.op = 'delete';
            delBtn.dataset.id = item.id;
            ops.appendChild(archBtn);
            ops.appendChild(delBtn);
            row.appendChild(ops);
            listEl.appendChild(row);
        });
        readAllBtn.hidden = !hasUnread || archived === 1;
    }

    function loadList(page, append) {
        page = page || 1;
        api('/notification/page?page=' + page + '&archived=' + archived).then(function (r) {
            if (r && r.resultCode === 200 && r.data) {
                render(r.data.list, append);
                currentPage = r.data.page;
                moreBtn.hidden = !r.data.hasMore;
                clearBtn.hidden = archived !== 1 || !r.data.total;
                loaded = true;
            }
        }).catch(function () {
            listEl.innerHTML = '';
            emptyEl.style.display = '';
        });
    }

    /* ------------------------------ 开合交互 ------------------------------ */
    function broadcastCloseSheets() {
        document.dispatchEvent(new CustomEvent('md3:close-drop-sheets', {
            detail: {except: panel.id}
        }));
    }

    function setOpen(open) {
        panel.dataset.open = open ? 'true' : 'false';
        panel.setAttribute('aria-hidden', open ? 'false' : 'true');
        btn.setAttribute('aria-expanded', open ? 'true' : 'false');
        if (open) {
            broadcastCloseSheets();
            loadList(1, false);
        }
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

    // v3.4.0 归档 / 删除按钮
    listEl.addEventListener('click', function (e) {
        var opBtn = e.target.closest ? e.target.closest('.md3-notice-op') : null;
        if (!opBtn) { return; }
        e.preventDefault();
        e.stopPropagation();
        var op = opBtn.dataset.op;
        var id = opBtn.dataset.id;
        var url = op === 'delete' ? '/notification/delete/' + id
                : (op === 'unarchive' ? '/notification/unarchive/' + id : '/notification/archive/' + id);
        api(url, 'POST').then(function () {
            refreshCount();
            loadList(1, false);
        }).catch(function () {});
    }, true);

    [inboxTab, archiveTab].forEach(function (tab) {
        tab.addEventListener('click', function () {
            archived = Number(tab.dataset.archived);
            inboxTab.classList.toggle('is-active', archived === 0);
            archiveTab.classList.toggle('is-active', archived === 1);
            loadList(1, false);
        });
    });
    moreBtn.addEventListener('click', function () { loadList(currentPage + 1, true); });
    clearBtn.addEventListener('click', function () {
        var msg = '确定清空所有已归档通知吗？此操作不可恢复。';
        function doClear() {
            api('/notification/clearArchived', 'POST').then(function () {
                refreshCount(); loadList(1, false);
            }).catch(function () {});
        }
        if (window.MD3 && window.MD3.confirm) {
            window.MD3.confirm(msg, {title: '清空归档', danger: true, okText: '清空'}).then(function (ok) {
                if (ok) { doClear(); }
            });
            return;
        }
        if (window.confirm(msg)) { doClear(); }
    });

    listEl.addEventListener('click', function (e) {
        if (e.target.closest && e.target.closest('.md3-notice-op')) { return; }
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

    document.addEventListener('md3:close-drop-sheets', function (e) {
        if (!e.detail || e.detail.except !== panel.id) { setOpen(false); }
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

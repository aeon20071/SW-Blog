/*!
 * SW-Blog · 社区能力（v3.4.0）
 * ---------------------------------------------------------------------------
 * - 用户主页关注 / 取消关注按钮，服务端已渲染初始状态，JS 只做切换与计数更新
 * - 仅在 #followBtn 存在时初始化
 */
(function (window, document) {
    'use strict';

    var btn = document.getElementById('followBtn');
    if (!btn) { return; }

    var userId = btn.getAttribute('data-userid');
    var following = btn.getAttribute('data-following') === 'true';
    var busy = false;

    btn.addEventListener('click', function () {
        if (busy) { return; }
        busy = true;
        var original = btn.textContent;
        btn.textContent = '处理中…';
        fetch('/follow/toggle/' + encodeURIComponent(userId), {
            method: 'POST',
            credentials: 'same-origin',
            headers: { 'X-Requested-With': 'XMLHttpRequest' }
        }).then(function (r) { return r.json(); }).then(function (r) {
            if (r && r.resultCode === 200 && r.data) {
                following = !!r.data.following;
                btn.textContent = following ? '已关注' : '+ 关注';
                btn.setAttribute('data-following', following ? 'true' : 'false');
                btn.classList.toggle('is-following', following);
                var counter = document.getElementById('followerCount');
                if (counter && typeof r.data.followers === 'number') {
                    counter.textContent = String(r.data.followers);
                }
                notify(following ? '已关注该用户' : '已取消关注');
            } else {
                notify(r && r.message ? r.message : '操作失败，请先登录', true);
                btn.textContent = original;
            }
        }).catch(function () {
            notify('网络异常，请稍后重试', true);
            btn.textContent = original;
        }).finally(function () {
            busy = false;
        });
    });

    function notify(message, isAlert) {
        if (window.MD3) {
            if (isAlert) { window.MD3.alert(message, {title: '提示', icon: 'error'}); }
            else { window.MD3.toast(message); }
            return;
        }
        window.alert(message);
    }
})(window, document);

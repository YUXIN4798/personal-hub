// 给后台表单里的路径输入框自动加「上传」按钮：
// <input data-upload="image"> 或 <input data-upload="video">
// 选文件 -> 前端先查体积（图片 6MB / 视频 100MB）-> 上传 -> 把 /uploads/xxx 填回输入框。
(function () {
  const LIMITS = { image: 6 * 1024 * 1024, video: 100 * 1024 * 1024, audio: 30 * 1024 * 1024 };
  const ACCEPT = { image: 'image/*', video: 'video/mp4,video/webm', audio: 'audio/mpeg,audio/mp4,audio/wav,audio/ogg' };
  const MB = bytes => Math.round(bytes / 1024 / 1024) + 'MB';

  function contextPath() {
    const index = window.location.pathname.indexOf('/admin/');
    return index > 0 ? window.location.pathname.slice(0, index) : '';
  }

  function csrfToken() {
    const input = document.querySelector('input[name="_csrf"]');
    return input ? input.value : '';
  }

  function attach(input) {
    const kind = ['video', 'audio'].includes(input.dataset.upload) ? input.dataset.upload : 'image';
    const wrapper = document.createElement('div');
    wrapper.className = 'mt-2 flex items-center gap-2';

    const button = document.createElement('button');
    button.type = 'button';
    button.textContent = '上传';
    button.className = 'border border-[var(--ph-border)] px-3 py-1.5 text-xs text-[var(--ph-text-dim)] hover:text-[var(--ph-accent)]';

    const status = document.createElement('span');
    status.className = 'text-xs text-[var(--ph-text-muted)]';

    const picker = document.createElement('input');
    picker.type = 'file';
    picker.accept = ACCEPT[kind];
    picker.hidden = true;

    input.insertAdjacentElement('afterend', wrapper);
    wrapper.append(button, status, picker);

    button.addEventListener('click', () => picker.click());
    picker.addEventListener('change', async () => {
      const file = picker.files && picker.files[0];
      if (!file) return;

      if (file.size > LIMITS[kind]) {
        alert('文件 ' + (file.size / 1024 / 1024).toFixed(1) + 'MB，超过 ' + MB(LIMITS[kind])
          + ' 限制，请压缩后重试');
        picker.value = '';
        return;
      }

      const body = new FormData();
      body.append('file', file);
      if (kind !== 'image') body.append('kind', kind);

      button.disabled = true;
      status.textContent = '上传中…';
      try {
        const response = await fetch(contextPath() + '/admin/upload', {
          method: 'POST',
          headers: { 'X-CSRF-TOKEN': csrfToken() },
          body
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
          const message = typeof payload.error === 'string'
            ? payload.error
            : payload.error && payload.error.message;
          throw new Error(message || '上传失败');
        }
        input.value = payload.url;
        input.dispatchEvent(new Event('input', { bubbles: true }));
        input.dispatchEvent(new Event('change', { bubbles: true }));
        status.textContent = '已上传';
      } catch (error) {
        status.textContent = '';
        alert(error.message || '上传失败，请稍后再试');
      } finally {
        button.disabled = false;
        picker.value = '';
      }
    });
  }

  const start = () => document.querySelectorAll('input[data-upload]').forEach(attach);
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', start);
  } else {
    start();
  }
})();

# WeChat DevTools Opening Rule

Only open the repository root in WeChat DevTools:

- Open: `C:\Users\admin\Desktop\estate managment`
- Do not open: `C:\Users\admin\Desktop\estate managment\miniprogram`

This repository uses the root [project.config.json](/C:/Users/admin/Desktop/estate%20managment/project.config.json) with:

- `miniprogramRoot = miniprogram/`
- `srcMiniprogramRoot = miniprogram/`

If WeChat DevTools shows a default template such as `Weixin`, `Hello World`, or `logs`, it means the wrong project mode was opened or the tool rewrote local cache. In that case:

1. Close the current WeChat DevTools project.
2. Delete the project record in WeChat DevTools.
3. Re-import the repository root.
4. Clear cache and compile again.

The real mini-program source is stored only in:

- [miniprogram](/C:/Users/admin/Desktop/estate%20managment/miniprogram)

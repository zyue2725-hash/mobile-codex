# Localization

Settings → General → Language supports **System**, **English**, **简体中文**, and **한국어**. Korean device locales use Korean, Chinese device locales use Simplified Chinese, and other device locales fall back to English. Changing the app language does not restart Codex, clear drafts, translate messages, change file contents, or change custom instructions. Recognition in the main chat requests the selected language (or the actual device locale for System); installed speech services determine availability.

UI strings are explicitly translated with `t(source)` in JavaScript and `Texts.t(source)` in Java. Korean source labels are the catalog keys. The English catalog is `app/src/main/assets/translations-en.json`; its web copy is `web/translations.js`. Keep both copies identical. Static text/attributes in the packaged HTML are captured before rendering. There is no general text replacement over user/model messages, filenames, terminal output, or editors.

Use named placeholders for messages with dynamic values. Do not translate protocol identifiers, model responses, or data received from tools. Tests cover catalog parity, missing keys, switching languages with existing drafts, and preserving user content. Native accessibility descriptions use Android resource locale selection.

## Adding Simplified Chinese

Chinese (Simplified) is offered only when its catalog is complete and its Android/Web copies pass the catalog check. The canonical Android catalog is `app/src/main/assets/translations-zh-Hans.json`; the packaged Web catalog is `app/src/main/assets/web/translations-zh-Hans.js`. Keep the Web object named `window.MobileCodexChinese` byte-for-byte equivalent in data to the Android JSON catalog.

Run `python3 tools/check_zh_catalog.py` before enabling the locale. It checks complete key coverage against the English catalog, rejects unexpected keys, verifies named placeholders, and verifies Android/Web catalog parity. Do not translate protocol identifiers, model responses, user messages, filenames, terminal output, or editor contents.

The completed locale is wired through the Android preference bridge, Web selector/resolver, explicit Java translation calls, native `values-b+zh+Hans` / `values-zh-rCN` strings, and the usage-widget renderer. `AppLanguageTest` verifies native catalog loading and fallback; `UsageWidgetTest` verifies localized widget labels; `tests/ui.test.cjs` verifies Web selection, placeholder substitution, and preservation of user content. Test language switching with existing drafts and long labels on a real device before publishing. A partial catalog is a development artifact only and must never be exposed as a selectable language.

README.md is the English entry point; README.ko.md is Korean. Keep installation, signing, and feature descriptions aligned.

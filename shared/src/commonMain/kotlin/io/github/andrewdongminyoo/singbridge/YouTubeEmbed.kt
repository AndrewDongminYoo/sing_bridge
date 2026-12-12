package io.github.andrewdongminyoo.singbridge

fun youtubeEmbedHtml(appId: String): String = youtubeEmbedHtml(appId, samplePreview = true)

fun youtubeEmbedHtml(appId: String, samplePreview: Boolean): String =
    buildYoutubeEmbedHtml(appId, youtubeCatalogHtml(), samplePreview)

internal fun buildYoutubeEmbedHtml(appId: String, catalogHtml: String, samplePreview: Boolean = false): String {
    require(Regex("[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)+").matches(appId))
    return """
        <!doctype html>
        <html lang="ko">
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <style>
        :root {
          --color-primary: #245e52;
          --color-background: #faf7ef;
          --color-text: #203b34;
          --color-secondary: #60756c;
          --color-border: #d8e1d9;
          --color-control-border: #7a8a81;
          --color-subtle: #e9f0e9;
          --color-accent: #e8be62;
          --color-notice: #f6edd5;
          --color-surface: #fff;
          --color-video: #000;
          --color-scrim: rgb(0 0 0 / 45%);
          --color-clear: transparent;
          --radius-control: 12px;
          --radius-card: 20px;
          --radius-badge: 6px;
          --space-4: 0.25rem;
          --space-8: 0.5rem;
          --space-12: 0.75rem;
          --space-16: 1rem;
          --space-24: 1.5rem;
          --space-32: 2rem;
          --type-title: 1.5rem/2.125rem;
          --type-content-title: 1.25rem/1.75rem;
          --type-section: 1.125rem/1.75rem;
          --type-body: 0.875rem/1.375rem;
          --type-label: 0.875rem/1.375rem;
          --type-caption: 0.75rem/1.125rem;
          --type-lyric-jp: 1.125rem/1.8125rem;
          --type-lyric-kr: 1.25rem/1.875rem;
          --touch-target: max(48px, 3rem);
        }
        * { box-sizing: border-box; }
        [hidden] { display: none !important; }
        html { font-size: 16px; }
        /* iOS WebKit scales this with Dynamic Type; every size below is in rem. */
        @supports (font: -apple-system-body) { html { font: -apple-system-body; } }
        body { margin: 0; background: var(--color-background); color: var(--color-text); font: var(--type-body) system-ui; -webkit-user-select: none; user-select: none; -webkit-touch-callout: none; }
        /* Taps on controls never start a selection; lyrics and typed text stay selectable. */
        main { max-width: 720px; margin: auto; padding: var(--space-24); }
        label, input { display: block; }
        input { width: 100%; padding: var(--space-12); margin: var(--space-8) 0; font: inherit; }
        input:not([type="checkbox"]) { min-height: var(--touch-target); border: 1px solid var(--color-control-border); border-radius: var(--radius-control); background: var(--color-surface); color: var(--color-text); }
        button { appearance: none; -webkit-appearance: none; min-height: var(--touch-target); padding: var(--space-8) var(--space-12); border: 1px solid var(--color-control-border); border-radius: var(--radius-control); background: var(--color-surface); color: var(--color-primary); font: 700 var(--type-label) system-ui; cursor: pointer; touch-action: manipulation; }
        button:not(:disabled):active { background: var(--color-subtle); box-shadow: inset 0 0 0 1px var(--color-border); }
        button:disabled { background: var(--color-subtle); color: var(--color-secondary); cursor: default; }
        .button-primary:not(:disabled) { background: var(--color-primary); color: var(--color-background); border-color: var(--color-primary); }
        .button-primary:not(:disabled):active { background: var(--color-text); border-color: var(--color-text); box-shadow: none; }
        button:focus-visible, input:focus-visible, summary:focus-visible { outline: 2px solid var(--color-primary); outline-offset: 3px; }
        #lyrics-panel-close, #find-another-song { background: var(--color-clear); }
        #lyrics-panel-open { background: var(--color-subtle); }
        section { overflow-wrap: anywhere; }
        .visually-hidden { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; }
        #practice-screen { overflow-y: auto; position: fixed; inset: 0; max-width: 720px; margin: auto; padding: var(--space-12) var(--space-24); display: grid; grid-template-columns: minmax(0, 1fr); grid-template-rows: auto clamp(200px, 30dvh, 300px) minmax(0, 1fr); gap: var(--space-8); }
        .practice-header { min-width: 0; }
        .practice-toolbar, .song-details { display: flex; align-items: center; gap: var(--space-8); }
        #practice-heading { margin: 0; font: 700 var(--type-section) system-ui; }
        #song-result { margin-block-start: var(--space-8); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
        .song-details { flex-wrap: wrap; }
        #song-display-mode { color: var(--color-primary); }
        #song-artist { margin: 0; }
        #viewport { min-width: 200px; min-height: 200px; border-radius: var(--radius-card); background: var(--color-video); }
        #player, iframe { display: block; width: 100%; height: 100%; border: 0; }
        #lyric-workspace { position: relative; min-width: 0; min-height: 0; display: grid; grid-template-columns: minmax(0, 1fr); grid-template-rows: auto minmax(6rem, 1fr) auto; gap: var(--space-8); }
        #lyric-window { position: relative; min-height: 0; overflow-y: auto; overscroll-behavior: contain; overflow-anchor: none; text-align: left; }
        #lyrics-timing { display: grid; gap: var(--space-12); }
        #subscription-actions { display: flex; flex-wrap: wrap; gap: var(--space-12); }
        .lyric-row { white-space: pre-wrap; margin: 0; overflow-wrap: anywhere; font: 700 var(--type-lyric-jp) system-ui; }
        button.lyric-row {
          display: block; width: 100%; padding: var(--space-16); border-radius: var(--radius-card);
          background: var(--color-surface); color: var(--color-text); text-align: inherit;
        }
        /* The same metadata is exposed via the button's accessible name. */
        button.lyric-row::before {
          content: attr(data-meta); content: attr(data-meta) / ""; display: block; margin-block-end: var(--space-4);
          color: var(--color-secondary); font: var(--type-caption) system-ui;
        }
        button.lyric-row:focus-visible { outline-offset: -4px; }
        button.lyric-row.is-selected { background: var(--color-subtle); border-color: var(--color-accent); }
        button.lyric-row.is-selected::before { color: var(--color-text); }
        button.lyric-row.is-playing { background: var(--color-primary); color: var(--color-surface); border-color: var(--color-primary); }
        button.lyric-row.is-playing:focus-visible { outline-color: var(--color-surface); }
        button.lyric-row.is-playing::before { color: var(--color-surface); }
        button.lyric-row.is-playing.is-repeating { border: 2px solid var(--color-accent); padding: calc(var(--space-16) - 1px); }
        button.lyric-row:not(:disabled):active { box-shadow: inset 0 0 0 1px var(--color-secondary); }
        .pronunciation-layer { display: block; margin-top: var(--space-4); font: 700 var(--type-lyric-kr) system-ui; }
        #lyrics-placeholder, .player-alert, #lyrics-status:not(:empty) {
          margin: 0; padding: var(--space-12); border-radius: var(--radius-control); background: var(--color-notice);
          display: flex; align-items: start; gap: var(--space-8);
        }
        #lyrics-plain:empty, #lyrics-status:empty { margin: 0; }
        #lyrics-placeholder.is-hidden-message { background: var(--color-clear); padding: 0; color: var(--color-secondary); }
        .lyric-hint { margin: var(--space-8) 0; }
        #lyrics-offset-value { margin: 0; font-variant-numeric: tabular-nums; }
        .practice-controls {
          display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: var(--space-8);
          padding-block-start: var(--space-8); border-top: 1px solid var(--color-border);
        }
        .sync-controls { display: grid; gap: var(--space-8); grid-template-columns: repeat(3, minmax(0, 1fr)); }
        .practice-action {
          display: flex; align-items: center; justify-content: center; gap: var(--space-4);
          min-height: var(--touch-target); padding: var(--space-8);
          border: 1px solid var(--color-control-border); border-radius: var(--radius-control);
          background: var(--color-surface); color: var(--color-primary); font: 700 var(--type-label) system-ui;
        }
        .practice-action .catalog-icon { inline-size: 1.125rem; block-size: 1.125rem; }
        .practice-action:disabled { background: var(--color-subtle); color: var(--color-secondary); }
        .practice-action:disabled .catalog-icon { background: var(--color-secondary); }
        #lyrics-sync summary { cursor: pointer; list-style: none; }
        #lyrics-sync summary::-webkit-details-marker { display: none; }
        .sync-panel {
          display: grid; gap: var(--space-8); padding: var(--space-12); border: 1px solid var(--color-border);
          margin-block-start: var(--space-8);
          border-radius: var(--radius-control); background: var(--color-surface);
        }
        #lyrics-sync p { margin: 0; color: var(--color-secondary); font: var(--type-caption) system-ui; }
        #sync-status { margin-top: var(--space-8); }
        #sync-status:empty { display: none; }
        @media (max-width: 599px) and (max-height: 620px) {
          button.lyric-row { padding-block: var(--space-12); }
          button.lyric-row.is-playing.is-repeating { padding-block: calc(var(--space-12) - 1px); }
        }
        .practice-controls button { min-width: 0; padding: var(--space-8) var(--space-4); font-variant-numeric: tabular-nums; }
        #lyrics-panel { width: min(560px, calc(100% - var(--space-24))); max-height: calc(100dvh - var(--space-24)); padding: var(--space-16); border: 1px solid var(--color-border); border-radius: var(--radius-card); background: var(--color-background); color: var(--color-text); overflow-y: auto; overscroll-behavior: contain; }
        #lyrics-panel::backdrop { background: var(--color-scrim); }
        .panel-toolbar { display: flex; align-items: center; justify-content: space-between; gap: var(--space-12); position: sticky; top: calc(-1 * var(--space-16)); padding: var(--space-8) 0; background: var(--color-background); }
        .panel-toolbar h2 { margin: 0; font: 700 var(--type-section) system-ui; }
        @media (min-width: 600px) and (max-height: 480px) {
          #practice-screen { max-width: none; grid-template-columns: minmax(200px, 1fr) minmax(240px, 1fr); grid-template-rows: auto minmax(200px, 1fr); }
          .practice-header { grid-column: 1 / -1; }
          #viewport { grid-column: 1; grid-row: 2; }
          #lyric-workspace { grid-column: 2; grid-row: 2; }
        }
        #lyric-window, input { -webkit-user-select: text; user-select: text; -webkit-touch-callout: default; }
        #song-credits { margin: 0; white-space: pre-wrap; }
        #practice-credits { margin-block-start: var(--space-4); }
        #lyrics-panel-open { justify-self: start; }
        .page-title { margin: 0; font: 700 var(--type-title) system-ui; }
        .section-title { margin: 0; font: 700 var(--type-section) system-ui; }
        .section-row, .credits-header { display: flex; align-items: center; gap: var(--space-8); }
        .section-row { justify-content: space-between; flex-wrap: wrap; margin-block: var(--space-24) var(--space-12); }
        .caption, .catalog-detail { color: var(--color-secondary); font: var(--type-caption) system-ui; }
        #catalog-status { margin: 0; color: var(--color-secondary); }
        #catalog-status:not(:empty) { margin-block-end: var(--space-12); }
        #catalog-count:empty { display: none; }
        #old-share summary { min-block-size: var(--touch-target); padding-block: var(--space-12); color: var(--color-primary); font-weight: 700; cursor: pointer; }
        #old-share-status:empty { display: none; }
        #catalog-list, #credits-list { display: grid; gap: var(--space-12); }
        .catalog-card, .credits-card {
          padding: var(--space-16); border: 1px solid var(--color-border); border-radius: var(--radius-card);
          background: var(--color-surface); color: var(--color-text);
        }
        .catalog-card {
          border-color: var(--color-control-border);
          display: flex; align-items: center; gap: var(--space-12); text-align: start;
          font: var(--type-body) system-ui;
        }
        .catalog-copy { display: grid; gap: var(--space-4); flex: 1; min-inline-size: 0; }
        .content-title { margin: 0; font: 700 var(--type-content-title) system-ui; }
        .catalog-mode { color: var(--color-primary); }
        .catalog-tile {
          display: grid; place-items: center; flex: none; inline-size: 3rem; block-size: 3rem;
          border-radius: var(--radius-control); background: var(--color-subtle);
        }
        .text-action, .icon-action {
          display: inline-flex; align-items: center; gap: var(--space-4); border: 0; background: var(--color-clear);
        }
        .text-action { padding-inline: 0; margin-block-start: var(--space-8); }
        .icon-action { flex: none; justify-content: center; min-inline-size: var(--touch-target); padding: 0; }
        .credits-header { margin-block-end: var(--space-16); }
        .credits-card p { margin: var(--space-4) 0 0; }
        .credits-card dl { display: grid; gap: var(--space-12); margin: var(--space-12) 0 0; }
        .credits-card dd { margin: var(--space-4) 0 0; white-space: pre-wrap; }
        /* Material Symbols Outlined: see composeResources/files/LICENSE-material-symbols.txt. */
        .catalog-icon, .player-alert::before, #lyrics-placeholder:not(.is-hidden-message)::before,
        #lyrics-status:not(:empty)::before {
          display: block; flex: none; inline-size: 1.5rem; block-size: 1.5rem; background: var(--color-primary);
          -webkit-mask: var(--icon) center / contain no-repeat; mask: var(--icon) center / contain no-repeat;
        }
        /* cspell:ignore Csvg Cpath */
        .icon-music { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M400-120q-66 0-113-47t-47-113q0-66 47-113t113-47q23 0 42.5 5.5T480-418v-422h240v160H560v400q0 66-47 113t-113 47Z'/%3E%3C/svg%3E"); }
        .icon-chevron { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M504-480 320-664l56-56 240 240-240 240-56-56 184-184Z'/%3E%3C/svg%3E"); background: var(--color-secondary); }
        .icon-back { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='m313-440 224 224-57 56-320-320 320-320 57 56-224 224h487v80H313Z'/%3E%3C/svg%3E"); }
        .icon-repeat { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M280-80 120-240l160-160 56 58-62 62h406v-160h80v240H274l62 62-56 58Zm-80-440v-240h486l-62-62 56-58 160 160-160 160-56-58 62-62H280v160h-80Z'/%3E%3C/svg%3E"); }
        .icon-skip-previous { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M220-240v-480h80v480h-80Zm520 0L380-480l360-240v480Zm-80-240Zm0 90v-180l-136 90 136 90Z'/%3E%3C/svg%3E"); }
        .icon-skip-next { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M660-240v-480h80v480h-80Zm-440 0v-480l360 240-360 240Zm80-240Zm0 90 136-90-136-90v180Z'/%3E%3C/svg%3E"); }
        .icon-tune { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M440-120v-240h80v80h320v80H520v80h-80Zm-320-80v-80h240v80H120Zm160-160v-80H120v-80h160v-80h80v240h-80Zm160-80v-80h400v80H440Zm160-160v-240h80v80h160v80H680v80h-80Zm-480-80v-80h400v80H120Z'/%3E%3C/svg%3E"); }
        .icon-rewind { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M860-240 500-480l360-240v480Zm-400 0L100-480l360-240v480Zm-80-240Zm400 0Zm-400 90v-180l-136 90 136 90Zm400 0v-180l-136 90 136 90Z'/%3E%3C/svg%3E"); }
        .icon-forward { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M100-240v-480l360 240-360 240Zm400 0v-480l360 240-360 240ZM180-480Zm400 0Zm-400 90 136-90-136-90v180Zm400 0 136-90-136-90v180Z'/%3E%3C/svg%3E"); }
        .icon-reset { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M440-122q-121-15-200.5-105.5T160-440q0-66 26-126.5T260-672l57 57q-38 34-57.5 79T240-440q0 88 56 155.5T440-202v80Zm80 0v-80q87-16 143.5-83T720-440q0-100-70-170t-170-70h-3l44 44-56 56-140-140 140-140 56 56-44 44h3q134 0 227 93t93 227q0 121-79.5 211.5T520-122Z'/%3E%3C/svg%3E"); }
        #toggle-lyrics::before { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M480-320q75 0 127.5-52.5T660-500q0-75-52.5-127.5T480-680q-75 0-127.5 52.5T300-500q0 75 52.5 127.5T480-320Zm0-72q-45 0-76.5-31.5T372-500q0-45 31.5-76.5T480-608q45 0 76.5 31.5T588-500q0 45-31.5 76.5T480-392Zm0 192q-146 0-266-81.5T40-500q54-137 174-218.5T480-800q146 0 266 81.5T920-500q-54 137-174 218.5T480-200Zm0-300Zm0 220q113 0 207.5-59.5T832-500q-50-101-144.5-160.5T480-720q-113 0-207.5 59.5T128-500q50 101 144.5 160.5T480-280Z'/%3E%3C/svg%3E"); }
        #toggle-lyrics:not(.lyrics-hidden)::before { --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='m644-428-58-58q9-47-27-88t-93-32l-58-58q17-8 34.5-12t37.5-4q75 0 127.5 52.5T660-500q0 20-4 37.5T644-428Zm128 126-58-56q38-29 67.5-63.5T832-500q-50-101-143.5-160.5T480-720q-29 0-57 4t-55 12l-62-62q41-17 84-25.5t90-8.5q151 0 269 83.5T920-500q-23 59-60.5 109.5T772-302Zm20 246L624-222q-35 11-70.5 16.5T480-200q-151 0-269-83.5T40-500q21-53 53-98.5t73-81.5L56-792l56-56 736 736-56 56ZM222-624q-29 26-53 57t-41 67q50 101 143.5 160.5T480-280q20 0 39-2.5t39-5.5l-36-38q-11 3-21 4.5t-21 1.5q-75 0-127.5-52.5T300-500q0-11 1.5-21t4.5-21l-84-82Zm319 93Zm-151 75Z'/%3E%3C/svg%3E"); }
        #toggle-lyrics::before {
          content: ""; flex: none; inline-size: 1.5rem; block-size: 1.5rem; background: var(--color-primary);
          -webkit-mask: var(--icon) center / contain no-repeat; mask: var(--icon) center / contain no-repeat;
        }
        .icon-info, .player-alert::before, #lyrics-placeholder:not(.is-hidden-message)::before,
        #lyrics-status:not(:empty)::before {
          --icon: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E%3Cpath d='M440-280h80v-240h-80v240Zm40-320q17 0 28.5-11.5T520-640q0-17-11.5-28.5T480-680q-17 0-28.5 11.5T440-640q0 17 11.5 28.5T480-600Zm0 520q-83 0-156-31.5T197-197q-54-54-85.5-127T80-480q0-83 31.5-156T197-763q54-54 127-85.5T480-880q83 0 156 31.5T763-763q54 54 85.5 127T880-480q0 83-31.5 156T763-197q-54 54-127 85.5T480-80Zm0-80q134 0 227-93t93-227q0-134-93-227t-227-93q-134 0-227 93t-93 227q0 134 93 227t227 93Zm0-320Z'/%3E%3C/svg%3E");
          content: "";
        }
        </style>
        <body><main>
        __CATALOG__
        <section id="discovery-screen" aria-labelledby="discovery-heading">
        <h1 id="discovery-heading" class="page-title" tabindex="-1">노래 찾기</h1>
        <div class="section-row">
        <h2 class="section-title">연습할 노래</h2>
        <span id="catalog-count" class="caption"></span>
        </div>
        <p id="catalog-status" role="status" aria-live="polite"></p>
        <div id="catalog-list"></div>
        <section aria-label="앱 정보">
        <button id="catalog-credits" class="text-action" type="button">
        <span class="catalog-icon icon-info" aria-hidden="true"></span>저작권 안내
        </button>
        <button id="catalog-restore-purchase" class="text-action" type="button" hidden>구매 복원</button>
        <p id="catalog-restore-status" role="status" class="caption"></p>
        <details id="old-share">
        <summary>이전 공유 코드</summary>
        <form id="old-share-form">
        <label for="old-share-code">받은 공유 메시지</label>
        <input id="old-share-code" type="text" maxlength="2048" autocomplete="off" autocapitalize="off" autocorrect="off" spellcheck="false">
        <button type="submit">확인</button>
        <p id="old-share-status" role="status"></p>
        </form>
        </details>
        </section>
        </section>
        <section id="practice-screen" aria-labelledby="practice-heading" hidden>
        <header class="practice-header">
        <div class="practice-toolbar">
        <button id="find-another-song" class="icon-action" type="button" aria-label="곡 목록으로 돌아가기">
        <span class="catalog-icon icon-back" aria-hidden="true"></span>
        </button>
        <h1 id="practice-heading" tabindex="-1">카탈로그 연습</h1>
        </div>
        <p id="song-result" class="content-title"></p>
        <div class="song-details">
        <span id="song-display-mode"></span>
        <p id="song-artist" class="caption"></p>
        </div>
        <p id="status" class="visually-hidden" role="status" aria-live="polite"></p>
        </header>
        <div id="viewport"><div id="player"></div></div>
        <p id="position" class="visually-hidden">0:00 / 0:00</p>
        __LYRICS__
        </section>
        <section id="credits-screen" aria-labelledby="credits-heading" hidden>
        <header class="credits-header">
        <button id="credits-back" class="icon-action" type="button" aria-label="돌아가기">
        <span class="catalog-icon icon-back" aria-hidden="true"></span>
        </button>
        <h1 id="credits-heading" class="page-title" tabindex="-1">저작권 안내</h1>
        </header>
        <div id="credits-list"></div>
        </section>
        </main>
        <script>
        const songResult = document.getElementById('song-result');
        const songArtist = document.getElementById('song-artist');
        const songDisplayMode = document.getElementById('song-display-mode');
        const repeatSong = document.getElementById('repeat-song');
        const repeatLabel = document.getElementById('repeat-label');
        const status = document.getElementById('status');
        const position = document.getElementById('position');
        const catalogStatus = document.getElementById('catalog-status');
        const discoveryScreen = document.getElementById('discovery-screen');
        const practiceScreen = document.getElementById('practice-screen');
        const creditsScreen = document.getElementById('credits-screen');
        const subscriptionActions = document.getElementById('subscription-actions');
        const subscribe = document.getElementById('subscribe');
        const restorePurchase = document.getElementById('restore-purchase');
        const retrySubscription = document.getElementById('retry-subscription');
        const subscriptionNotice = document.getElementById('subscription-notice');
        const billing = window.singBridgeBilling ?? window.webkit?.messageHandlers?.singBridgeBilling;
        const analytics = window.singBridgeAnalytics ?? window.webkit?.messageHandlers?.singBridgeAnalytics;
        const catalogRestore = document.getElementById('catalog-restore-purchase');
        const catalogRestoreStatus = document.getElementById('catalog-restore-status');
        let player = null, ready = false, apiReady = false, foreground = true, visible = false;
        let currentSession = null, creditsOrigin = null, apiFailed = false, repeatEnabled = true;
        const samplePreview = __SAMPLE_PREVIEW__;
        catalogRestore.hidden = samplePreview || !billing;
        catalogRestoreStatus.hidden = true;
        let nextAccessCheckId = 0;
        function playerStatus(message, prominent = false) {
          status.textContent = message;
          status.className = prominent ? 'player-alert' : 'visually-hidden';
        }
        function pause() { if (player && typeof player.pauseVideo === 'function') player.pauseVideo(); }
        function canPlay() { return foreground && !document.hidden && !practiceScreen.hidden && !lyricsPanel.open && visible; }
        function isCurrent(session) { return session && currentSession === session && !session.failed; }
        function discardSessionLyrics(session) {
          session.lyricRequest?.abort();
          clearTimeout(session.lyricTimer);
          session.lyricRequest = null; session.payload = null; session.lyricsLoaded = false;
        }
        function stopSession() {
          const previous = currentSession;
          currentSession = null; ready = false;
          if (previous) {
            discardSessionLyrics(previous);
            clearTimeout(previous.playerTimer);
            clearTimeout(previous.entitlementTimer);
          }
          pause();
          if (player) player.destroy();
          player = null;
          resetLyrics();
          position.textContent = '0:00 / 0:00';
        }
        function showCatalog() {
          stopSession(); visible = false;
          practiceScreen.hidden = true; creditsScreen.hidden = true; discoveryScreen.hidden = false;
          window.scrollTo?.(0, 0); document.getElementById('discovery-heading').focus();
        }
        document.getElementById('find-another-song').addEventListener('click', showCatalog);
        function updateRepeatLabel() {
          repeatLabel.textContent = repeatEnabled ? '곡 반복 끄기' : '곡 반복 켜기';
        }
        updateRepeatLabel();
        repeatSong.addEventListener('click', function() {
          repeatEnabled = !repeatEnabled;
          updateRepeatLabel();
          if (ready && player) player.setLoop(repeatEnabled);
          refreshLyrics();
        });
        window.singBridgePause = function() { foreground = false; pause(); };
        window.singBridgeResume = function() {
          const wasForeground = foreground;
          foreground = true;
          if (!wasForeground) requestLyricAccess();
        };
        document.addEventListener('visibilitychange', function() { if (document.hidden) pause(); });
        new IntersectionObserver(function(entries) {
          visible = entries[0].intersectionRatio >= 0.5;
          if (!visible) pause();
        }, { threshold: [0, 0.5, 1] }).observe(document.getElementById('viewport'));
        window.singBridgeYouTubeApiFailed = function() {
          if (apiReady) return;
          apiFailed = true;
          catalogStatus.textContent = 'YouTube에 연결하지 못했어요. 연결을 확인하고 앱을 완전히 종료한 뒤 다시 실행해 주세요.';
        };
        const apiTimer = setTimeout(window.singBridgeYouTubeApiFailed, 15000);
        window.onYouTubeIframeAPIReady = function() {
          clearTimeout(apiTimer); apiReady = true; apiFailed = false; catalogStatus.textContent = '';
        };
        function failPlayer(session, message) {
          if (!isCurrent(session)) return;
          session.failed = true; discardSessionLyrics(session);
          clearTimeout(session.playerTimer);
          clearTimeout(session.entitlementTimer);
          subscriptionActions.hidden = true;
          ready = false; pause();
          if (player) player.destroy();
          player = null; resetLyrics();
          position.textContent = '0:00 / 0:00';
          setLyricStatus('영상 재생이 중단되어 가사 연습을 종료했어요.');
          playerStatus(message, true);
        }
        function matchesSessionVideo(session) {
          if (!isCurrent(session) || !player) return false;
          const videoUrl = player.getVideoUrl();
          const videoId = videoUrl ? new URL(videoUrl).searchParams.get('v') : null;
          if (!videoId || videoId === session.song.videoId) return true;
          failPlayer(session, '선택한 곡이 아닌 영상으로 바뀌어 연습을 멈췄어요. 곡 목록에서 다시 선택해 주세요.');
          songResult.textContent = ''; document.getElementById('song-credits').textContent = '';
          songArtist.textContent = ''; songDisplayMode.textContent = '';
          return false;
        }
        function generateDisplayId() {
          if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
            return crypto.randomUUID().toLowerCase();
          }
          const bytes = new Uint8Array(16);
          if (typeof crypto !== 'undefined' && typeof crypto.getRandomValues === 'function') {
            crypto.getRandomValues(bytes);
          } else {
            for (let i = 0; i < bytes.length; i++) bytes[i] = Math.floor(Math.random() * 256);
          }
          bytes[6] = (bytes[6] & 0x0f) | 0x40;
          bytes[8] = (bytes[8] & 0x3f) | 0x80;
          const hex = Array.from(bytes, byte => byte.toString(16).padStart(2, '0')).join('');
          return hex.slice(0, 8) + '-' + hex.slice(8, 12) + '-' + hex.slice(12, 16) + '-' + hex.slice(16, 20) + '-' + hex.slice(20);
        }
        function maybeReportLyricDisplay(session) {
          if (samplePreview || !analytics || !isCurrent(session) || session.displayReported) return;
          if (!ready || !player || player.getPlayerState() !== 1 || !canPlay() || !matchesSessionVideo(session)) return;
          if (session.lyricAccess !== 'active' || !session.lyricsLoaded || lyricsHidden || !phraseIndices.length) return;
          session.displayReported = true;
          try {
            analytics.postMessage('catalog_lyric_displayed|' + generateDisplayId() + '|' + session.song.id + '|' + session.song.displayMode);
          } catch (_) {
            // Analytics failures never block playback or lyric display.
          }
        }
        function applySessionLyrics(session) {
          if (!isCurrent(session) || !ready || session.lyricAccess !== 'active' || !session.lyricsLoaded) return;
          applyCatalogLyrics(session.song, session.payload);
          maybeReportLyricDisplay(session);
        }
        function updateSessionLyricAccess(session, notice) {
          const state = session.lyricAccess;
          subscriptionActions.hidden = samplePreview || state === 'active' || state === 'checking';
          subscribe.hidden = samplePreview || !billing || state !== 'inactive' || notice === 'pending';
          restorePurchase.hidden = samplePreview || !billing || state === 'active' || state === 'checking';
          retrySubscription.hidden = samplePreview || (state !== 'unavailable' && notice !== 'pending');
          if (session.lyricAccess === 'active') {
            if (!session.lyricRequest) return loadSessionLyrics(session);
            return;
          }
          discardSessionLyrics(session);
          const messages = {
            checking: '구독 상태를 확인하고 있어요…',
            inactive: '가사를 보려면 월간 구독이 필요해요.',
            unavailable: '구독 상태를 확인하지 못했어요.'
          };
          resetLyrics(messages[session.lyricAccess]);
        }
        function scheduleEntitlementCheck(session, expiration) {
          const remaining = expiration - Date.now();
          session.entitlementTimer = setTimeout(() => {
            if (!isCurrent(session)) return;
            if (Date.now() < expiration) return scheduleEntitlementCheck(session, expiration);
            requestLyricAccess();
          }, Math.min(remaining, 2147483647));
        }
        window.singBridgeSetLyricAccess = function(checkId, state, notice, expiration) {
          const session = currentSession;
          if (samplePreview || !isCurrent(session) || session.accessCheckId !== checkId) return;
          clearTimeout(session.entitlementTimer);
          session.lyricAccess = ['active', 'inactive', 'checking'].includes(state) ? state : 'unavailable';
          if (state === 'active' && Number.isFinite(expiration)) {
            if (expiration > Date.now()) scheduleEntitlementCheck(session, expiration);
            else session.lyricAccess = 'inactive';
          }
          const notices = {
            error: '구매를 완료하지 못했어요. 잠시 후 다시 시도해 주세요.',
            restoreError: '구매를 복원하지 못했어요. 구매할 때 사용한 스토어 계정을 확인해 주세요.',
            noPurchase: '이 스토어 계정에서 이용 중인 구독을 찾지 못했어요.',
            noOffer: '월간 구독 상품을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.',
            pending: '스토어에서 결제를 처리하고 있어요. 결제가 완료되면 다시 확인해 주세요.'
          };
          subscriptionNotice.textContent = Object.hasOwn(notices, notice) ? notices[notice] : '';
          return updateSessionLyricAccess(session, notice);
        };
        function requestLyricAccess() {
          const session = currentSession;
          if (samplePreview || !isCurrent(session)) return;
          session.accessCheckId = ++nextAccessCheckId;
          window.singBridgeSetLyricAccess(session.accessCheckId, billing ? 'checking' : 'unavailable');
          billing?.postMessage('refresh:' + session.accessCheckId);
        }
        function requestStoreAction(action) {
          const session = currentSession;
          if (samplePreview || !isCurrent(session) || !billing) return;
          billing.postMessage(action + ':' + session.accessCheckId);
        }
        subscribe.addEventListener('click', () => requestStoreAction('purchase'));
        restorePurchase.addEventListener('click', () => requestStoreAction('restore'));
        retrySubscription.addEventListener('click', requestLyricAccess);
        catalogRestore.addEventListener('click', () => {
          if (!samplePreview) billing?.postMessage('restore:0');
        });
        window.singBridgeSetCatalogRestore = function(state) {
          if (samplePreview) return;
          catalogRestore.disabled = state === 'checking';
          catalogRestoreStatus.hidden = false;
          const messages = {
            checking: '구매를 복원하고 있어요…',
            active: '구독을 복원했어요.',
            inactive: '이 스토어 계정에서 이용 중인 구독을 찾지 못했어요.',
            unavailable: '구매를 복원하지 못했어요. 구매할 때 사용한 스토어 계정을 확인해 주세요.'
          };
          catalogRestoreStatus.textContent = Object.hasOwn(messages, state) ? messages[state] : '';
        };
        async function openCatalogSong(songId) {
          const song = catalogSongs.find(item => item.id === songId);
          if (!song) { catalogStatus.textContent = '목록에서 연습할 곡을 골라 주세요.'; return; }
          if (!song.videoId) { catalogStatus.textContent = '데모 영상을 준비 중이에요. 업로드가 끝나면 연습할 수 있어요.'; return; }
          if (!apiReady) {
            catalogStatus.textContent = apiFailed
              ? 'YouTube에 연결하지 못했어요. 연결을 확인하고 앱을 완전히 종료한 뒤 다시 실행해 주세요.'
              : 'YouTube에 연결하고 있어요. 잠시 후 다시 선택해 주세요.';
            return;
          }
          stopSession();
          const session = {
            song, lyricAccess: samplePreview ? 'active' : 'checking',
            lyricRequest: null, failed: false, lyricsLoaded: false, payload: null, displayReported: false
          };
          currentSession = session;
          discoveryScreen.hidden = true; creditsScreen.hidden = true; practiceScreen.hidden = false;
          songResult.textContent = song.title;
          songArtist.textContent = song.artist; songDisplayMode.textContent = catalogDisplayMode(song);
          document.getElementById('song-credits').textContent = song.credits;
          document.getElementById('practice-heading').focus();
          catalogStatus.textContent = ''; playerStatus('영상을 준비하고 있어요…');
          const container = document.createElement('div'); container.id = 'player';
          document.getElementById('viewport').replaceChildren(container);
          session.playerTimer = setTimeout(function() {
            if (isCurrent(session) && !ready) failPlayer(session, '영상을 준비하지 못했어요. 곡 목록에서 다시 선택해 주세요.');
          }, 15000);
          player = new YT.Player('player', {
            videoId: song.videoId,
            playerVars: { autoplay: 0, controls: 1, fs: 0, playsinline: 1, rel: 0, loop: repeatEnabled ? 1 : 0,
              playlist: song.videoId, origin: '__APP_ORIGIN__' },
            events: {
              onReady: function() {
                if (!isCurrent(session)) return;
                clearTimeout(session.playerTimer); ready = true;
                player.setLoop(repeatEnabled);
                if (!canPlay()) pause();
                playerStatus('재생 버튼을 눌러 연습을 시작하세요.'); applySessionLyrics(session);
              },
              onStateChange: function(event) {
                if (!isCurrent(session) || !matchesSessionVideo(session)) return;
                if (event.data === 1 && !canPlay()) { pause(); return; }
                const messages = { '0': repeatEnabled ? '같은 곡을 다시 재생해요.' : '재생이 끝났어요.', '1': '재생 중', '2': '일시정지', '3': '영상을 불러오는 중…' };
                if (messages[event.data]) playerStatus(messages[event.data]);
                if (event.data === 1) maybeReportLyricDisplay(session);
              },
              onAutoplayBlocked: function() {
                if (!isCurrent(session)) return;
                playerStatus('영상 안의 재생 버튼을 눌러 주세요.', true);
              },
              onError: function(event) {
                failPlayer(session, event.data === 153
                  ? 'YouTube가 앱 연결을 확인하지 못했어요. 곡 목록에서 다시 선택해 주세요. (153)'
                  : '이 곡의 영상을 재생할 수 없어 연습을 멈췄어요. 곡 목록으로 돌아가 주세요.');
              }
            }
          });
          const lyrics = updateSessionLyricAccess(session);
          subscriptionNotice.textContent = '';
          requestLyricAccess();
          return lyrics;
        }
        async function loadSessionLyrics(session) {
          const { song } = session;
          const request = new AbortController();
          session.lyricRequest = request;
          setLyricStatus('가사를 불러오고 있어요…');
          session.lyricTimer = setTimeout(function() {
            if (!isCurrent(session) || request.signal.aborted || session.lyricsLoaded) return;
            request.abort(); setLyricStatus('가사를 불러오지 못했어요. 곡 목록에서 다시 선택해 주세요.');
          }, 15000);
          try {
            const payload = await catalogLyricSource.load(song.id, request.signal);
            if (!isCurrent(session) || request.signal.aborted) return;
            session.payload = validateCatalogLyrics(song, payload); session.lyricsLoaded = true;
            clearTimeout(session.lyricTimer); applySessionLyrics(session);
          } catch (_) {
            if (!isCurrent(session) || request.signal.aborted) return;
            clearTimeout(session.lyricTimer); setLyricStatus('가사를 불러오지 못했어요. 곡 목록에서 다시 선택해 주세요.');
          }
        }
        function catalogDisplayMode(song) {
          return song.displayMode === 'original-with-hangul' ? '원문 + 한글 읽기' : '원문만 제공';
        }
        function catalogIcon(name) {
          const icon = document.createElement('span');
          icon.className = 'catalog-icon icon-' + name;
          icon.setAttribute('aria-hidden', 'true');
          return icon;
        }
        function creditField(label, value) {
          const field = document.createElement('div');
          const term = document.createElement('dt'), description = document.createElement('dd');
          term.className = 'caption'; term.textContent = label; description.textContent = value;
          field.append(term, description);
          return field;
        }
        function showCredits(origin) {
          creditsOrigin = { practice: !practiceScreen.hidden, focus: origin };
          pause(); practiceScreen.hidden = true; discoveryScreen.hidden = true; creditsScreen.hidden = false;
          const list = document.getElementById('credits-list'); list.replaceChildren();
          for (const song of catalogSongs) {
            const section = document.createElement('section'), heading = document.createElement('h2');
            const artist = document.createElement('p'), fields = document.createElement('dl');
            section.className = 'credits-card';
            heading.className = 'content-title'; heading.textContent = song.title;
            artist.className = 'caption'; artist.textContent = song.artist;
            fields.append(creditField('제공되는 가사', catalogDisplayMode(song)), creditField('저작권 안내', song.credits));
            if (song.videoId) fields.append(creditField('영상', '공식 YouTube 영상'));
            section.append(heading, artist, fields); list.append(section);
          }
          document.getElementById('credits-heading').focus(); window.scrollTo?.(0, 0);
        }
        function closeCredits() {
          creditsScreen.hidden = true;
          practiceScreen.hidden = !creditsOrigin?.practice; discoveryScreen.hidden = !!creditsOrigin?.practice;
          creditsOrigin?.focus?.focus(); creditsOrigin = null;
        }
        document.getElementById('catalog-credits').addEventListener('click', function() { showCredits(this); });
        document.getElementById('practice-credits').addEventListener('click', function() { showCredits(this); });
        document.getElementById('credits-back').addEventListener('click', closeCredits);
        try {
          // Keep the original app origin and clear only data owned by the retired practice flow.
          localStorage.removeItem('singbridge.practice.v1');
          localStorage.removeItem('singbridge.pronunciation-target.v1');
        } catch (_) {
          // Storage can be unavailable. Leave the catalog usable and retry on the next page load.
        }
        const oldShareCode = document.getElementById('old-share-code');
        const oldShareStatus = document.getElementById('old-share-status');
        document.getElementById('old-share-form').addEventListener('submit', function(event) {
          event.preventDefault();
          const message = oldShareCode.value;
          const code = message.length <= 2048 && /singbridge:1:[A-Za-z0-9_-]{11}:([1-9][0-9]*):(-?(?:0|[1-9][0-9]*))(?![0-9.:])/.exec(message);
          if (code && Number.isSafeInteger(Number(code[1])) && Math.abs(Number(code[2])) <= 600000) {
            oldShareCode.value = '';
            oldShareStatus.textContent = '연습 공유 기능이 종료됐어요.';
          } else {
            oldShareStatus.textContent = '공유 코드를 읽지 못했어요. 받은 메시지를 그대로 붙여 넣어 주세요.';
          }
        });
        const catalogList = document.getElementById('catalog-list');
        for (const song of catalogSongs) {
          const button = document.createElement('button'); button.type = 'button'; button.className = 'catalog-card';
          const tile = document.createElement('span'); tile.className = 'catalog-tile';
          tile.append(catalogIcon('music'));
          const copy = document.createElement('span'); copy.className = 'catalog-copy';
          const title = document.createElement('span'); title.className = 'content-title'; title.textContent = song.title;
          const detail = document.createElement('span'); detail.className = 'catalog-detail';
          detail.textContent = song.artist + (song.videoId ? '' : ' · 데모 영상 준비 중');
          const mode = document.createElement('span'); mode.className = 'catalog-mode'; mode.textContent = catalogDisplayMode(song);
          copy.append(title, detail, mode);
          button.append(tile, copy, catalogIcon('chevron'));
          button.addEventListener('click', () => openCatalogSong(song.id)); catalogList.append(button);
        }
        if (catalogSongs.length) document.getElementById('catalog-count').textContent = '샘플 ' + catalogSongs.length + '곡';
        if (!catalogSongs.length) catalogStatus.textContent = '아직 연습할 곡이 없어요.';
        function time(seconds) {
          const value = Math.max(0, Math.floor(Number.isFinite(seconds) ? seconds : 0));
          return Math.floor(value / 60) + ':' + String(value % 60).padStart(2, '0');
        }
        setInterval(function() {
          if (ready && !matchesSessionVideo(currentSession)) return;
          refreshLyrics();
          if (!ready) return;
          position.textContent = time(player.getCurrentTime()) + ' / ' + time(player.getDuration());
        }, 250);
        </script>
        <script src="https://www.youtube.com/iframe_api" onerror="window.singBridgeYouTubeApiFailed()"></script>
        </body></html>
    """.trimIndent().replace("__APP_ORIGIN__", "https://$appId")
        .replace("__SAMPLE_PREVIEW__", samplePreview.toString())
        .replace("__LYRICS__", youtubeLyricsHtml())
        .replace("__CATALOG__", catalogHtml)
}

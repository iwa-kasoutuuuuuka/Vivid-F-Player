# <img src="docs/images/app_icon.png" width="48" height="48"> Vivid F Player

モダンなデザインと使いやすさを追求した、Android用ビデオプレイヤーアプリです。
A video player app for Android, designed for modern aesthetics and ease of use.

## バージョン情報 (Version Info)
- **Current Version**: v1.2.26
- **Latest Build**: [`app-debug.apk`](app/build/outputs/apk/debug/app-debug.apk) ([直接ダウンロード / Direct Download](https://github.com/iwa-kasoutuuuuuka/Vivid-F-Player/raw/main/app/build/outputs/apk/debug/app-debug.apk))

Androidの端末内(SDカード含む)のフォルダや、NAS等のSMB共有フォルダを設定して、ファイル名順に動画ファイルを連続再生するだけ。
Simply configure folders within your Android device (including SD cards) or SMB shares (NAS) and play video files continuously in filename order.

電波が悪いキャンプ場で🍺飲みながら垂れ流しで動画を観るアプリ。
An app for "flowing" videos while drinking beer 🍺 at a campsite with poor reception.

複数のフォルダを管理し、ファイル名順での連続再生やレジューム再生に対応しています。
It supports multi-folder management, continuous playback in alphabetical order, and resume playback.

![Main Screen](docs/images/screenshot_main.png)
![Settings Dialog](docs/images/screenshot_settings.png)

## 🚀 主な機能 / Key Features

- **🛡️ 堅牢なセキュリティとプライバシー保護 (Security & Privacy)**:
  - **音声キャプチャ遮断**: `AudioAttributes` をシステムコンポーネントのみに限定（`ALLOW_CAPTURE_BY_SYSTEM`）。不正な外部録音アプリから再生音声を保護。 / Audio playback capture restricted to system components only.
  - **最小権限のストレージアクセス**: 読み取り専用権限（`READ`）のみを永続化し、読み取り専用SDカードやUSB OTGドライブでも安全に動作。登録解除時にはURI権限を即時解放。 / Read-only SAF permission persistence preventing crash on read-only external storage.
  - **セキュアなSMB接続**: Android Keystore (AES-256-GCM) 暗号化保存に加え、入力サニタイズ（パストラバーサルや不正記号の除去）と接続エラー時のログ漏洩防止。 / Encrypted SMB credentials with strict input validation and zero-leak error handling.
- **⚡ 爆速再生エンジン＆超高速ファイル走査 (High Performance)**:
  - **瞬時再生開始 (Instant Start)**: 再生開始バッファを 600ms（従来の1/4）に最適化し、タップした瞬間に動画が再生開始。 / Optimized playback buffer to 600ms for instant start.
  - **15秒バックバッファ保持 (Instant Rewind)**: ダブルタップ巻き戻し（10秒戻し）時に再ダウンロードが不要、メモリから遅延ゼロで瞬時復帰。 / 15s back-buffer enables 0ms instant rewinds.
  - **ローカルフォルダ走査の数十倍高速化 (Batch Query)**: `DocumentsContract` による直接一括クエリにより、大量動画フォルダの読み込み待機時間を大幅短縮。 / Direct ContentResolver batch query loads 100+ files in milliseconds.
  - **連続再生のシームレス化 (Subtitle Cache)**: 字幕ファイル一覧のプロセス共有インメモリキャッシュにより、次の動画への切り替え待ち時間（1〜3秒）を完全解消。 / Process-wide in-memory subtitle cache makes playlist track switches instant.
  - **大文字小文字対応の自然順ソート (Case-Insensitive Sort)**: 大文字・小文字の混在（例: `EP01` と `ep02`）も自然順で完璧にソート、かつメモリ割り当てゼロで高速。 / Zero-allocation case-insensitive natural order sorting.
  - **幅広い動画フォーマット対応 (Format Support)**: mp4, mkv, avi に加え、mov, webm, ts, flv, m4v, 3gp に対応。 / Supports mp4, mkv, avi, mov, webm, ts, flv, m4v, 3gp.
- **🎬 モダンな再生コントロール / Modern Playback**:
  - **タイムライン・シークバー＆時間表示 (Timeline SeekBar & Time Display)**: 直感的なシークバーと現在時間/総時間（例: `14:20 / 45:00`）表示。バッファ進捗（二重プログレス）表示やシーク後の跳ね戻り防止ガードを備え、長編動画のスキップも自由自在。 / Dual-progress timeline seek bar and timestamp labels with anti-jitter guard.
  - **画面向き固定切替 (Screen Orientation Lock)**: 上部バーのアイコンをタップするだけで「横画面固定」「縦画面固定」「自動回転（センサー追従）」を瞬時に切り替え。寝転がり視聴時の誤反転防止や縦型動画の再生に最適。 / Toggle Landscape, Portrait, and Full Sensor Auto-Rotate modes from the top bar.
  - **直感的操作＆ループ**: YouTube風ジェスチャー（長押し倍速、ダブルタップスキップ）、ピンチズーム（1.0x〜3.0x）、画面ロック、ABループ機能。 / YouTube-style gestures, Pinch Zoom (1.0x–3.0x), Screen Lock, and AB Loop.
- **⛺ キャンプ・省電力特化機能 / Camping & Power Saving**:
  - **画面完全消灯ポケットモード (Pocket Mode)**: 画面ブラックアウトに加え、画面輝度を極小値（0.01f）へ強制減光。誤タッチ防止と超省電力を両立し、ワンタップで元の輝度・画面へ即復帰。 / Screen blackout with hardware backlight dimming (0.01f) and touch protection; one tap restores original brightness.
  - **極低輝度ナイトモード (Extra Dim / Night Mode)**: 真っ暗なテント内でも眩しくない半透明ブラックオーバーレイ。 / Soft dimming overlay for pitch-dark tents.
  - **時計＆バッテリー常時確認 (Status Bar)**: コントロールバーに現在時刻とバッテリー残量（🔋%）を表示。 / Real-time clock and battery level on controls.
  - **5分自動スリープ保護 (Sleep Protection)**: 一時停止から5分経過で画面常時点灯を解除しバッテリー激減・寝落ちを防止。 / Automatically releases wake-lock 5 min after pausing.
- **🔊 音響強化 / Enhanced Audio**:
  - **ボイスブースト (Voice Boost)**: `LoudnessEnhancer` により、焚き火や屋外の環境音の中でもセリフ・人の声をくっきり強調。 / Boost speech frequencies over ambient noise using hardware audiofx.
  - **音声トラック切り替え (Audio Track Selection)**: 主音声/副音声や多言語音声トラックをダイアログから手軽に選択可能。 / Easily switch audio streams and secondary audio.
- **📂 マルチフォルダ管理・ソート・動画サムネイル / Folder Management, Sorting & Thumbnails**:
  - **フォルダ内ソート機能 (Folder Sort)**: 動画一覧のソートボタンから、名前順（昇順/降順・自然順）、更新日時（新しい順/古い順）、ファイルサイズ（大きい順/小さい順）を切り替え可能。設定はフォルダごとに保存され、連続再生順にも即時反映。 / Sort files per folder by Name (Natural Asc/Desc), Date (Newest/Oldest), or Size (Largest/Smallest), synced immediately with continuous playback order.
  - **動画サムネイル表示 (Video Thumbnails & Disk/Memory Cache)**: 各ファイルのプレビュー画像を16:9角丸カードで美しく表示。メモリキャッシュ＋ディスクキャッシュ＋3並列制限＋失敗キャッシュにより、高速スクロール時もカクつかず瞬時に表示。 / Fast memory + disk cached 16:9 video thumbnails with bounded concurrency and negative caching.
  - **☁️ Google Drive / クラウド動画再生 (Google Drive & Cloud Playback)**: OAuth設定不要で、アプリ内の「Google Drive / 動画を追加」から複数動画を選択して連続再生・ソートに対応。さらに Google Drive アプリから「他のアプリで開く」での直接再生（`ACTION_VIEW`）にも対応。 / Play Google Drive videos directly via SAF multi-pick playlists or "Open with Vivid F Player" (`ACTION_VIEW`) without OAuth setup.
  - ローカルおよびSMBフォルダを複数登録・管理可能。 / Register multiple local or SMB folders.
  - 未再生の動画に鮮やかな「未視聴 (NEW)」バッジを表示。進捗バーと合わせて視聴状況が一目で把握可能。 / Unwatched video badge and resume progress bars.
- **🌐 SMBストリーミング / SMB Streaming**: NAS等のSMB共有から直接再生。認証情報は Android Keystore で暗号化して保存。 / Play directly from SMB shares; credentials are encrypted with the Android Keystore.
- **📄 字幕サポート / Subtitle Support**: 同一ファイル名の字幕（.srt, .ass, .vtt）の自動読み込みと手動選択。 / Auto-loading and manual selection of subtitles.
- **🌙 Vividデザイン / Vivid Design**: グラスモーフィズムを採用したモダンなUIと、リストでの再生進捗表示。 / Modern glassmorphism UI with progress indicators in lists.
- **🎵 バックグラウンド再生 / Background Play**: 画面オフや他アプリ使用中でも音声再生を継続。 / Continuous audio playback in the background.
- 📺 **ピクチャー・イン・ピクチャー (PiP) / Picture-in-Picture**: 再生中にホームへ戻ると自動で小窓表示（設定でON/OFF）。上部バーのPiPボタンからも移行でき、小窓から前へ/再生・一時停止/次へを操作可能。 / Auto-enters a floating window when you go Home during playback (toggle in Settings), or via the PiP button; the window offers Previous / Play-Pause / Next.
- 🖐️ **ジェスチャーコントロール / Gesture Control**: 明るさ、音量、シーク、ズームを直感的に操作。 / Intuitively control brightness, volume, seeking, and pinch-zoom.
- ⚡ **カスタマイズ自在 / Full Customization**: スキップ秒数（5s/10s/30s/60s）、長押し倍速（1.5x〜3.0x）、再生速度（0.5x〜2.0x）を好みに設定可能。 / Configurable skip duration, fast-forward speed, and base playback speed.
- 🔖 **レジューム再生 / Resume Playback**: 続きから再生。 / Resume from where you left off.

## 🎮 操作方法・ジェスチャーガイド / Controls & Gestures

動画再生画面では、直感的なタッチ操作とジェスチャーに対応しています。
The video player screen supports intuitive touch operations and gestures.

| 操作 / Operation | アクション / Action | 説明 / Description |
| :--- | :--- | :--- |
| **画面左側 上下スワイプ / Left Vertical Swipe** | 輝度調整 / Brightness | 画面の明るさを 0% 〜 100% でスムーズに微調整 / Smoothly adjust screen brightness from 0% to 100% |
| **画面右側 上下スワイプ / Right Vertical Swipe** | 音量調整 / Volume | メディア音量を 0% 〜 100% で直感的に調整 / Intuitively adjust media volume from 0% to 100% |
| **2本指ピンチイン・アウト / Pinch Zoom** | 画面ズーム / Zoom | 1.0x 〜 3.0x までシームレスに拡大・縮小 / Seamless zoom from 1.0x to 3.0x |
| **ダブルタップ（拡大中） / Double-Tap while Zoomed** | 等倍リセット / Reset Zoom | 拡大表示中にダブルタップすると瞬時に等倍 (1.0x) にリセット / Quickly reset zoom back to 1.0x |
| **左側ダブルタップ / Left Double-Tap** | 巻き戻し / Rewind | 動画を指定秒数（5s/10s/30s/60s 設定可）前へシーク / Seek backward by configured seconds |
| **左側トリプルタップ / Left Triple-Tap** | 動画の先頭に戻す / Rewind to Start | 素早く3回タップで動画の先頭（0:00）に即座に戻る / Rapid 3 taps immediately rewinds to the beginning of the video (0:00) |
| **右側ダブルタップ / Right Double-Tap** | 早送り / Forward | 動画を指定秒数（5s/10s/30s/60s 設定可）先へシーク / Seek forward by configured seconds |
| **「前へ」ボタン / Previous Button** | 先頭復帰 / 前の動画 / Rewind / Previous | 3秒以上再生中は「動画の先頭」へ戻る。3秒以内または長押しで「前の動画」へ移動 / Seeks to start if playing > 3s; goes to previous video if <= 3s or on long-press |
| **画面長押し / Long Press** | 高速倍速再生 / Fast Forward | 押している間だけ設定倍速（1.5x〜3.0x）で再生、離すと元の速度に復帰 / Plays at configured speed while holding, restores original speed on release |
| **画面端スワイプ（戻るジェスチャー） / Back Gesture** | 誤操作防止保護 / Back Guard | ポケットモード中は画面復帰、ロック中はロック通知を表示し誤終了をブロック / Prevents accidental player exit while locked or in Pocket Mode |
| **ポケットモード / Pocket Mode** | 画面消灯 / Blackout | 上部バーの画面消灯アイコンで完全ブラックアウト。画面タップで復帰 / Black out screen to save battery and lock touches; tap to wake |
| **音声トラック / Audio Track** | 音声切り替え / Switch Audio | 上部バーの音声アイコンから主音声・副音声・多言語音声を切り替え / Switch between multi-language or alternate audio tracks |
| **画面ロック / Screen Lock** | 誤操作防止 / Lock Touch | コントロールバーの鍵アイコンでジェスチャーとタップ操作をロック / Lock gestures and controls via the lock icon on the top bar |
| **画面の向き切替 / Orientation Toggle** | 画面回転固定 / Screen Orientation | 横画面固定・縦画面固定・自動回転（センサー追従）をワンタップで切り替え / Cycle through Landscape, Portrait, and Full Sensor Auto-Rotate |
| **シークバー操作 / Seek Bar Drag** | 任意位置へジャンプ / Seek Video | スライダーをドラッグして希望の再生位置へ即座に移動 / Drag the timeline slider to immediately seek to any position |
| **ABループ / AB Loop** | 区間繰り返し / Segment Repeat | A点とB点を指定して特定シーンのみを繰り返しループ再生 / Loop a specific scene by setting A and B points |
| **アスペクト比切替 / Aspect Ratio** | 画面サイズ変更 / Resize | フィット、全画面拡大、固定幅・高さなどの表示比率を順次切り替え / Cycle through Fit, Fill, Zoom, Fixed Width, and Fixed Height |

---

## ⚙️ 設定メニュー詳細 / Settings Menu Options

再生画面上部の歯車アイコン（⚙️）または一覧画面の設定ボタンから、利用スタイルに合わせた柔軟なカスタマイズが可能です。設定は即座に反映され、プロセス全体で同期されます。
From the gear icon (⚙️) on the playback screen or settings on the list screen, you can customize options to match your watching style. Settings apply immediately and synchronize across the app.

- **⏩ スキップ秒数 / Double-Tap Skip Duration**:
  - `5秒` / `10秒 (標準)` / `30秒` / `60秒`
  - 画面左右のダブルタップでスキップする秒数を好みに合わせて選択できます。 / Configure the forward/rewind seek duration for double-tap gestures.
- **⚡ 長押し倍速 / Fast-Forward Speed**:
  - `1.5x` / `2.0x (標準)` / `2.5x` / `3.0x`
  - 再生中に画面を長押ししている間の早送り再生速度を指定できます。指を離すと元の再生速度に戻ります。 / Set the playback speed while holding down the screen. Returns to normal speed upon release.
- **🗣️ ボイスブースト / Voice Boost**:
  - `ON / OFF`
  - Android標準の音響効果（`LoudnessEnhancer`）を活用し、セリフや会話音声をくっきり強調（+8dB）します。キャンプ場の焚き火や川のせせらぎ、屋外の風音、小音量視聴時でも声が埋もれず聞き取りやすくなります。 / Enhances human voices (+8dB) using hardware audio effects. Great for outdoor ambient noise like campfires.
- **🌙 ナイトモード (極低輝度) / Night Mode (Extra Dim)**:
  - `ON / OFF`
  - 端末の最小輝度設定よりもさらに暗くする半透明ブラックフィルターを適用します。真っ暗なテント内や寝室での視聴時でも、目への刺激を抑え快適に動画を楽しめます。 / Applies a gentle translucent dark overlay below the system minimum brightness for pitch-black tents or bedrooms.
- **🎵 バックグラウンド再生 / Background Playback**:
  - `ON / OFF`
  - 他のアプリに切り替えたり、画面をオフ（スリープ）にしても音声の再生を継続します。 / Keeps playing audio even when switching apps or locking the screen.
- **📺 ホームでPiP表示 / Picture-in-Picture on Home**:
  - `ON / OFF`
  - 再生中にホームボタンやホームジェスチャーで戻った際、自動的に画面隅の小型フローティング小窓（PiP）に切り替わります。 / Automatically transitions into a floating PiP window when returning Home during playback.
- **⏱️ おやすみタイマー / Sleep Timer**:
  - `オフ` / `15分` / `30分` / `45分` / `60分` / `90分` / `120分`
  - 指定した時間が経過すると自動で再生を停止します。 / Automatically stops playback after the specified duration.

---

## 🔒 SMB共有の設定とセキュリティ / SMB Setup & Security

自宅のNASやPCの共有フォルダを追加し、Wi-Fi経由で大容量の動画を直接ストリーミング再生できます。
You can add shared folders from your home NAS or PC and stream videos directly over Wi-Fi.

- **接続手順 / How to Connect**:
  1. フォルダ一覧の「SMB共有を追加」をタップ
  2. サーバーIPまたはホスト名（例: `192.168.1.100` または `mynas.local`）を入力
  3. 共有名（例: `video` や `movies`）を入力
  4. 認証が必要な場合はユーザー名・パスワードを入力（ドメイン指定時は `DOMAIN\user` 形式も対応）
- **堅牢な暗号化セキュリティ (v1.2.18以降) / Keystore Encryption**:
  - パスワードはURLなどの平文文字列には一切保存されません。
  - **Android Keystore (AES-256-GCM)** を用いて端末内のセキュアストレージに暗号化保存されます。
  - クラウドバックアップや機種変更時のデータ移行からも自動除外され、認証情報の外部流出を防止します。
- **入力アシスト＆サニタイズ / Input Sanitization**:
  - 日本語IME（全角・かな入力）によるアドレスの誤入力を自動でNFKC正規化・フィルタリングします。
  - パストラバーサル（`..`）や不正記号（`@`, `?`, `#`）の検証により、安全なURIを生成します。パスワード前後の意図的な空白も保護されます。

---

## 📲 APKのインストール方法 / How to Install APK

1. [最新の app-debug.apk](https://github.com/iwa-kasoutuuuuuka/Vivid-F-Player/raw/main/app/build/outputs/apk/debug/app-debug.apk) をAndroid端末でダウンロードします。
2. ダウンロード完了通知またはファイルマネージャーから APK ファイルをタップします。
3. 初回インストール時は「設定」画面が表示されます。「この提供元のアプリを許可」を有効にしてください。
4. 「インストール」をタップすれば完了です。

---

## 📁 フォルダ構成 / Directory Structure

```text
Vivid-F-Player/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/videoplayer/
│   │   │   │   ├── data/          # データモデル、リポジトリ、履歴管理 / Data models, repositories, history
│   │   │   │   ├── player/        # ExoPlayerの管理、バックグラウンド再生サービス / ExoPlayer management, background service
│   │   │   │   ├── ui/            # アクティビティ、フラグメント、UIコンポーネント / Activities, fragments, UI components
│   │   │   │   └── util/          # 自然順ソートなどのユーティリティ / Utilities like natural sort
│   │   │   └── res/               # レイアウト、アイコン、テーマ設定 / Layouts, icons, themes
│   └── build.gradle.kts           # モジュールレベルのビルド設定 / Module-level build config
├── build.gradle.kts               # プロジェクトレベルのビルド設定 / Project-level build config
└── settings.gradle.kts            # プロジェクト設定 / Project settings
```

## 🛠 セットアップとビルド / Setup and Build

1. Android Studio を開き、本プロジェクトをインポートします。 / Open Android Studio and import this project.
2. プロジェクト同期（Gradle Sync）を完了させます。 / Complete Gradle Sync.
3. `Run` ボタンを押して実機またはエミュレータで実行します。 / Press the `Run` button to execute on a device or emulator.

コマンドラインでビルドする場合（JDK 17 が必要） / To build from the command line (requires JDK 17):

```bash
./gradlew assembleDebug   # Windows: gradlew.bat assembleDebug
```

APK は `app/build/outputs/apk/debug/app-debug.apk` に出力されます。 / The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## 🔋 バックグラウンド再生の安定化について / Background Playback Stability

v1.2.2以降、以下の対策を講じていますが、端末側の設定が必要な場合があります。
Since v1.2.2, the following measures have been implemented, but device-side settings may still be required.

### ソフトウェア側の対策 / Software Measures
- ExoPlayerの `WakeMode (WAKE_MODE_LOCAL)` 設定によるCPUスリープ防止 / CPU sleep prevention via ExoPlayer's `WakeMode`.
- MediaSessionへの `SessionActivity` 設定によるサービス生存性向上 / Improved service persistence via `SessionActivity` in MediaSession.
- フォアグラウンドサービス（`START_STICKY`）による再起動保証 / Restart guarantee via Foreground Service (`START_STICKY`).

### バックグラウンド再生が停止する場合の確認事項 / Troubleshooting Background Playback
Androidのバージョンや端末（Xperia, Samsung, AQUOSなど）によっては、ソフト側の対策だけでは不十分な場合があります。以下の設定を確認してみてください。
Depending on the Android version or device (Xperia, Samsung, AQUOS, etc.), software measures may not be enough. Please check the following settings:

1. **バッテリー最適化の解除 / Disable Battery Optimization** (最も重要 / Most Important):
   端末の「設定」 > 「アプリ」 > 「Vivid F Player」 > 「バッテリー」にて、「制限なし」または「最適化しない」に設定してください。 / Go to "Settings" > "Apps" > "Vivid F Player" > "Battery" and set to "Unrestricted" or "Don't optimize".
   - **さらに / Further**: 「設定」 > 「バッテリー」 > 「アプリのバッテリーセーバー」 > 「Vivid F Player」 > 「制限なし (No restrictions)」を選択。 / "Settings" > "Battery" > "App battery saver" > "Vivid F Player" > "No restrictions".

2. **自動起動の許可 / Allow Autostart**:
   端末の「設定」 > 「アプリ」 > 「権限」 > 「自動起動」にて、本アプリをONにしてください。 / Go to "Settings" > "Apps" > "Permissions" > "Autostart" and turn ON for this app.

3. **Xiaomi特有の設定 / Xiaomi Specific Settings**:
   - **アプリのロック / Lock App**: 最近使用したアプリ画面で本アプリを下にスワイプし、鍵アイコンをタップしてロックしてください。 / Swipe down on the app in the Recents screen and tap the lock icon.
   - **MIUI最適化のオフ / Disable MIUI Optimization**: 開発者オプションにて「MIUI最適化」をOFFにしてください（※上級者向け）。 / Disable "MIUI Optimization" in Developer Options (Advanced users only).

4. **通知の許可 / Allow Notifications**:
   バックグラウンド再生の制御には通知権限が必要です。 / Notification permission is required for background playback control.

## 🔄 更新履歴 / Update History

### v1.2.26 (2026-12-13)
- **フォルダ内ソート機能の追加 / Folder Sorting**:
  * 動画一覧のツールバーにソートボタン（並び替えダイアログ）を追加。名前順（昇順/降順・自然順）、更新日時（新しい順/古い順）、ファイルサイズ（大きい順/小さい順）に対応。 / Added toolbar sort button with 6 sort orders (Natural Name Asc/Desc, Date Newest/Oldest, Size Largest/Smallest).
  * ソート順はフォルダ単位で保存され、PiP・バックグラウンド再生中を含め連続再生のプレイリスト順へ即時同期。再スキャンなしでメモリ上から瞬時に並び替え。 / Sort order persists per folder and syncs immediately with continuous playback (including during PiP/background play) without re-scanning storage.
- **Google Drive / クラウド動画再生に対応 / Google Drive & Cloud Video Playback**:
  * フォルダ一覧画面に「Google Drive / 動画を追加」ボタンを追加。SAF（`OpenMultipleDocuments`）経由で複数動画を登録し、連続再生・ソート・レジュームに対応（`CloudVideoRepository`）。 / Added "Google Drive / Add Videos" button via SAF `OpenMultipleDocuments` with full playlist, sort, and resume support.
  * Google Drive アプリ等からの「他のアプリで開く」（`ACTION_VIEW` / `video/*`）による直接再生に対応。 / Added `ACTION_VIEW` intent support for direct playback from Google Drive and other apps.
- **パフォーマンス大幅改善（サクサク化） / Major Performance Optimizations**:
  * **タップ即再生＆動画リストキャッシュ**: ローカル・SMB・クラウドの動画リストをプロセス共有キャッシュ（TTL 60秒）化し、キャッシュミス時も対象動画を先行再生しつつ裏でプレイリストを取得することでタップ後の待ち時間を最小化。 / Added 60s shared video-list cache and immediate playback launch with background playlist fetch.
  * **SMB 256KB 先読みバッファ**: `SmbDataSource` に 256KB の先読みバッファを実装し、SMB ネットワーク往復（RTT）を大幅削減。 / Added 256KB read-ahead buffering in `SmbDataSource` for smoother SMB streaming and seeking.
  * **サムネイル生成の最適化**: 同時デコード数を 3 並列に制限（`limitedParallelism(3)`）し、失敗URIのネガティブキャッシュおよび `cacheDir` ディスクキャッシュを追加。 / Bounded thumbnail decoding to 3 concurrent workers with negative caching and JPEG disk cache.
  * **一覧・再生UIの軽量化＆R8設定**: 一覧画面の `onResume()` を進捗バー・未視聴バッジのみの Payload 部分更新へ変更し、`ResumeManager` を共有化。再生画面の ABループ監視タイマーを必要な間のみ稼働させ、R8 リリース最適化設定（`proguard-rules.pro`）を整備。 / Switched file list resume refresh to payload-only updates, gated AB-loop polling timer, and added R8 release rules.
  * **ユニットテスト追加**: `VideoSortOrderTest`（JUnit 4）を追加して全ソート順と境界値を検証。 / Added `VideoSortOrderTest` unit tests.

### v1.2.24 (2026-10-26)
- **セキュリティ・脆弱性対策の強化 / Security & Vulnerability Hardening**:
  * **音声キャプチャ保護**: `AudioAttributes` のキャプチャポリシーを `ALLOW_CAPTURE_BY_SYSTEM` に制限し、サードパーティ製アプリによるプライベート動画音声の録音を防止。 / Restricted audio capture policy to system components only.
  * **最小権限の原則と読み取り専用メディア対応**: フォルダ選択時の永続化権限を `FLAG_GRANT_READ_URI_PERMISSION` のみに限定（読み取り専用SDカード/OTGドライブでのクラッシュも解消）し、フォルダ解除時の権限解放と `READ_EXTERNAL_STORAGE` の `maxSdkVersion="32"` 制限を適用。 / Enforced least-privilege read-only SAF permissions and proper permission release on folder removal.
  * **SMB入力検証とKeystore自己修復**: サーバー/共有名の不正文字（`@`, `?`, `#`）やパストラバーサル（`..`）を検証、パスワード前後の意図的な空白を保持、接続エラー時の内部パスログ露出を抑止、Keystore鍵無効化時の自動再生成に対応。 / Hardened SMB input validation, password preservation, log sanitization, and Keystore recovery.
- **デバッグ・不具合修正 / Bug Fixes & Stability**:
  * **PiP・バックグラウンド再生中の重複起動防止 (`singleTask` + `onNewIntent`)**: PiP小窓やバックグラウンド再生中に一覧から別の動画を選択した際、プレイヤー画面が多重起動して2曲飛ばしや再生停止が起きる不具合を修正。 / Prevented duplicate `PlayerActivity` instances when switching videos during PiP or background play.
  * **ポケットモードの輝度復帰バグ修正**: 手動で輝度変更せずにポケットモードへ入った際、解除後にシステム標準輝度（`-1.0f`）へ戻らず画面が暗いままになる不具合を修正。 / Fixed system default brightness restoration when exiting Pocket Mode.
  * **ポケットモード・画面ロック中のシステム「戻る」ジェスチャー保護**: 画面端スワイプによる誤終了を防止（ポケットモード中は画面復帰、ロック中はロック通知を表示）。 / Blocked accidental system Back gestures while in Pocket Mode or Screen Lock.
  * **レジューム位置の上書き保護**: ネットワーク切断エラー時（`STATE_IDLE`）や連続スキップ遷移中に、保存済みの再生位置が `0:00` で上書きされる不具合を修正。 / Protected saved resume positions from being overwritten during `STATE_IDLE` or async track transitions.
  * **トリプルタップ・長押し倍速・おやすみタイマー等の改善**: 左トリプルタップ直後にコントロールが誤表示される現象の抑止、PiP移行時や画面停止時の倍速解除保証、おやすみタイマーの選択肢拡充（45分/90分/120分）、Android Lint エラー（全53件）の完全解消。 / Fixed triple-tap control toggle, fast-forward reset on PiP/stop, sleep timer options, and all 53 Android Lint errors.

### v1.2.23 (2026-10-07)
- **高速ファイル走査のNull安全性向上 / Fast Batch Query Null-Safety & Fallback**:
  * `tryFastQuery` 内での Cursor 文字列取得時の Null チェックを徹底強化し、安全なフォールバック機構を導入。 / Hardened null checks on Cursor string retrieval in `tryFastQuery` with safe fallback to legacy traversal.
- **字幕キャッシュのプロセス共有 / Process-Wide Shared Subtitle Cache**:
  * 一覧画面走査時の字幕インデックスを共有キャッシュ化し、動画再生開始時のファイル探索待ち時間を 0ms に短縮。 / Shared directory subtitle index across processes, enabling 0ms subtitle resolution on initial playback.
- **字幕ファイル厳密マッチング / Accurate Subtitle Matching**:
  * 部分一致から完全一致および区切り文字（`.`, `_`）判定へ刷新し、似た名前の動画ファイル間での字幕誤紐付けを防止。 / Strict base-name and delimited language suffix matching prevents incorrect subtitle pairing.
- **対応動画フォーマットの大幅拡張 / Extended Video Format Support**:
  * `.mov`, `.webm`, `.ts`, `.flv`, `.m4v`, `.3gp` の再生に新規対応（ローカルおよびSMB共有）。 / Added support for `.mov`, `.webm`, `.ts`, `.flv`, `.m4v`, and `.3gp` across local and SMB repositories.
- **大文字小文字対応の自然順ソート / Case-Insensitive Zero-Allocation Natural Sort**:
  * `EP01` と `ep02` のような大文字小文字が混在したファイル名でも自然順で美しく整列。メモリ割り当てゼロで高速。 / Zero-allocation natural sort now handles mixed-case filenames (`EP01` vs `ep02`) perfectly.
- **最新APK提供 / Latest APK**: 最新ビルド `app-debug.apk` を更新。 / Updated bundled `app-debug.apk`.

### v1.2.22 (2026-10-07)
- **爆速再生開始＆バッファ最適化 / Instant Playback & Buffer Optimization**:
  * 再生開始バッファを 600ms（従来の1/4）にチューニングし、タップ直後の再生待ち時間を大幅削減。 / Tuned start buffer to 600ms, cutting launch latency by ~75%.
  * 15秒のバックバッファ（`setBackBuffer(15_000, true)`）を常時保持し、10秒巻き戻し（ダブルタップ）時にメモリから遅延ゼロで瞬時に巻き戻し再生。 / 15s retained back-buffer enables 0ms instant rewinds without re-buffering.
- **ローカルフォルダ走査の数十倍高速化 / Fast ContentResolver Batch Query**:
  * `DocumentsContract` による直接一括クエリにより、100本以上の動画が含まれる大容量フォルダでも瞬時に読み込み完了（従来の10〜30倍高速）。 / Replaced slow iterative file calls with native `DocumentsContract` batch queries (10x–30x faster scanning).
- **字幕インメモリキャッシュによるシームレス連続再生 / In-Memory Subtitle Indexing**:
  * 初回フォルダ走査時に字幕ファイルをインデックス化。次の動画へ進む際のファイル一覧再スキャンを完全撤廃し、トラック切り替え時の1〜3秒の待機時間を完全解消。 / Built in-memory subtitle index during folder load, eliminating 1–3s latency during playlist track transitions.
- **ゼロアロケーション自然順ソート / Zero-Allocation NaturalOrderComparator**:
  * ソート時の文字列切り出しやオブジェクト生成をゼロ化し、大量動画スクロール時のGC負荷を排除。 / In-place pointer comparison eliminates all memory allocations during sorting.
- **RecyclerView描画最適化 / RecyclerView Measure Throttling**:
  * リスト項目の固定サイズ化（80dp）とキャッシュ強化により、スクロールの引っ掛かりを解消。 / Locked row heights with `hasFixedSize` and tuned view cache for smoother scrolling.

### v1.2.21 (2026-10-06)
- **設定ダイアログの安定性向上 / Settings Stability & RadioGroup Bug Fix**:
  * 設定画面のラジオボタンIDを明示化し、選択状態の不整合や解除バグを修正。 / Explicit IDs assigned to all settings radio buttons, fixing selection desync bugs.
- **ジェスチャー競合ガード / Gesture Conflict Prevention**:
  * ピンチズーム操作中に音量や明るさが誤って変動しないようマルチタッチ排他制御を追加。 / Multitouch gesture isolation prevents accidental brightness/volume adjustments during pinch zoom.
- **ピンチズーム中央ピボット固定＆動画切替時等倍リセット / Pinch Zoom Centering & Auto Reset**:
  * 画面中央を基準に拡大縮小するよう固定し、別動画への切り替え時に自動で1.0x等倍にリセット。 / Centered zoom pivot and auto-reset zoom scale to 1.0x on video transition.
- **ボイスブーストのライフサイクル自動再適用 / AudioFx Voice Boost Lifecycle Hooking**:
  * 再生準備完了やトラック切り替え時に `LoudnessEnhancer` を自動再アタッチし、確実な音声強化を保証。 / Automatically rebinds `LoudnessEnhancer` upon player ready and track change.
- **ポケットモード時の画面バックライト極小化 / Pocket Mode Backlight Dimming**:
  * 画面ブラックアウトに加え、ハードウェア輝度を `0.01f` に強制設定。ポケット内での発熱と電池消費を極小化。 / Forces backlight brightness to `0.01f` on Pocket Mode entry for true ultra-low battery consumption.
- **バックグラウンドCPU負荷低減 / Background CPU Throttling**:
  * コントロール非表示中はバッテリー監視タイマーを停止し、不要なCPUウェイクアップを防止。 / Pauses battery/time polling while controls are hidden to conserve CPU and battery.

### v1.2.20 (2026-10-06)
- **キャンプ・省電力特化機能スイート / Camping & Power Saving Suite**:
  * **ポケットモード (Pocket Mode)**: 画面を完全ブラックアウトし誤タッチをガード。動画・音声を再生したままポケットやテント内に置くことができ、ワンタップで即復帰。 / Screen blackout with touch guard for running audio/video in pocket; single tap wakes up.
  * **極低輝度ナイトモード (Extra Dim)**: 端末の最小輝度を下回るダークオーバーレイ。夜のテントや暗室での眩しさを大幅低減。 / Translucent overlay darker than system minimum brightness for pitch-dark tents.
  * **時計＆バッテリー常時確認 (Status Bar)**: コントロールバーにシステム時刻とバッテリー残量（🔋%）を表示。 / Real-time clock and battery level monitor on top controls.
  * **5分自動スリープ保護 (Auto-Sleep Protection)**: 一時停止したまま5分経過すると画面常時点灯を解除し、寝落ち時の電池消耗を防止。 / Releases wake-lock 5 minutes after pausing to prevent overnight battery drain.
- **音響強化 / Audio Enhancements**:
  * **ボイスブースト (Voice Boost)**: ハードウェアエフェクト（`LoudnessEnhancer`）でセリフや会話を +8dB 強調。焚き火や環境音に負けない明瞭な音声を再生。 / Speech intelligibility boost (+8dB gain) over ambient outdoor/bonfire noise.
  * **音声トラック切り替え (Audio Track Selection)**: 主音声・副音声や多言語音声をツールバーから手軽に選択可能。 / Switch between multiple audio tracks and secondary audio channels.
- **再生操作の拡張 / Enhanced Controls & Gestures**:
  * **ピンチズーム (Pinch Zoom)**: 2本指ピンチで 1.0x 〜 3.0x までシームレス拡大。拡大中のダブルタップで即座に等倍リセット。 / Seamless 1.0x–3.0x pinch-to-zoom; double-tap to reset.
  * **ダブルタップスキップ秒数の設定**: 設定画面から 5s / 10s / 30s / 60s を選択可能。 / Configurable double-tap skip duration (5s/10s/30s/60s).
  * **長押し倍速の設定**: 設定画面から 1.5x / 2.0x / 2.5x / 3.0x を選択可能。 / Configurable long-press fast-forward speed (1.5x/2.0x/2.5x/3.0x).
- **未視聴（NEW）バッジ表示 / Unwatched Video Badge**:
  * 未再生の動画に「未視聴」バッジを表示。視聴済みの進捗バーと合わせて視聴ステータスが一目瞭然に。 / Vibrant "NEW" pill badge for unplayed videos.

### v1.2.19 (2026-10-02)
- **「動画の先頭に戻す」機能の追加 / Rewind to Start**:
  * **「前へ」ボタンのスマート化**: 3秒以上再生中に「前へ」ボタンを押すと、動画の先頭（0:00）にシーク。3秒以内または長押しで「前の動画」へ移動。PiP操作にも連動。 / Smart Previous button: rewinds to 0:00 if playing > 3s; goes to previous file if <= 3s or long-pressed. Works in PiP as well.
  * **左側トリプルタップ操作**: 画面左側を素早く3回タップするだけで、一瞬で動画の先頭（0:00）に戻るジェスチャーを追加。 / Added left-side rapid triple-tap gesture to immediately rewind to the beginning (0:00).
  * **インジケーター表示**: 先頭復帰時に画面中央へ「0:00」の視覚的フィードバックを表示。 / Visual indicator feedback ("0:00") when rewinding to start.
  * **最新APK提供 / Latest APK**: 最新ビルド `app-debug.apk` を更新。 / Updated bundled `app-debug.apk`.

### v1.2.18 (2026-09-30)
- **SMB認証情報の暗号化 / Encrypted SMB Credentials**:
  * パスワードをURLに含めて平文保存していた方式を廃止し、Android Keystore (AES-GCM) で暗号化して保存するように変更。 / Credentials are no longer stored in plaintext inside the share URL; they are encrypted with an Android Keystore AES-GCM key.
  * 以前のバージョンで登録したSMBフォルダは初回起動時に自動移行（レジューム情報に残っていたパスワードも除去）。 / Folders registered with older versions are migrated automatically on first launch, including scrubbing passwords from resume data.
  * 暗号化済み認証情報はバックアップ/端末移行の対象外に。 / Encrypted credentials are excluded from backup and device transfer.
- **設定の即時反映 / Settings Sync**:
  * 一覧画面で変更した設定（再生速度・リピート・バックグラウンド再生など）が、開いている再生画面にも即座に反映されるように修正。おやすみタイマーもどの画面から設定しても再生を停止するように。 / Settings changed on the list screen now apply immediately to an open player; the sleep timer stops playback no matter which screen it was set from.
- **バグ修正 / Bug Fixes**:
  * 最後のファイルの再生が終わった状態でアプリを離れるとクラッシュする問題を修正（バックグラウンド再生ON時）。 / Fixed a crash when leaving the app after the last file finished playing with Background Playback enabled.
  * SMBフォルダ追加ダイアログで日本語キーボードの全角/かな入力によりアドレスが壊れる問題を修正。 / Fixed the SMB dialog accepting full-width/kana input from Japanese keyboards, which broke addresses.
- **動作確認 / Verified**: ローカルのSMBサーバーを使い、一覧取得・ストリーミング再生・字幕・連続再生・誤ったパスワード時の動作を確認。 / Tested listing, streaming, subtitles, continuous playback and wrong-password handling against a local SMB server.
- **最新APK提供 / Latest APK**: リポジトリ内に最新ビルド `app-debug.apk` を同梱・更新。 / Bundled latest `app-debug.apk` in the repository for direct download.

### v1.2.17 (2026-09-30)
- **ピクチャー・イン・ピクチャー (PiP) の実装 / Picture-in-Picture Implemented**:
  * 再生中にホームへ戻ると自動でPiPに移行（Android 12以降はスムーズな自動移行）。設定の「ホームでPiP表示」でON/OFF可能。 / Auto-enters PiP when going Home during playback (seamless on Android 12+); toggle via "Picture-in-Picture on Home" in Settings.
  * 上部バーにPiPボタンを追加。PiPウィンドウから前へ/再生・一時停止/次へを操作可能。 / Added a PiP button to the top bar; the PiP window has Previous / Play-Pause / Next controls.
  * PiPウィンドウを閉じた時は、バックグラウンド再生がOFFなら一時停止。 / Closing the PiP window pauses playback unless Background Playback is enabled.
- **ビルドエラーの修正 / Build Fix**:
  * v1.2.14 のアイコン差し替えで残っていた古いリソース参照（`ic_loop`, `ic_aspect_ratio`）を修正し、ビルドできない状態を解消。 / Fixed stale icon references left over from v1.2.14 that prevented the project from compiling.
- **連続再生・リピートの修正 / Continuous Playback & Repeat Fixes**:
  * リピート「ALL」で同じ動画がループし続け、次のファイルへ進まない不具合を修正。フォルダ末尾から先頭へ戻るように。 / Fixed "Repeat ALL" looping the current video forever; it now wraps from the last file back to the first.
  * シャッフル再生がフォルダ内のファイル間で機能するように修正。 / Shuffle now actually picks random files within the folder.
- **バックグラウンド再生の安定化 / Background Playback Stability**:
  * MediaSessionをサービスに登録し、フォアグラウンド通知が確実に表示されるように修正（通知が出ずにサービスが強制終了される問題を解消）。 / Registered the MediaSession with the service so the foreground notification is always posted.
  * 一時停止中にホームへ戻った際のクラッシュを修正。 / Fixed a crash when leaving the app while paused with Background Playback enabled.
  * 戻るボタン/おやすみタイマーで再生画面を閉じた場合は、バックグラウンド再生ONでも再生を停止するように変更。 / Closing the player (Back button / sleep timer) now stops playback even with Background Playback enabled.
  * 設定変更後に再生画面へ戻るとプレイヤーが解放されていて再生できない不具合を修正。 / Fixed the player being released under a still-open player screen.
- **レジューム再生の改善 / Resume Improvements**:
  * 動画の切り替え時にも再生位置を保存し、長時間の連続再生後も正しく「続きから」再生できるように。 / Position is now saved on every track change, so resume works after long continuous sessions.
  * 最後まで視聴した動画は先頭から再生。 / Fully watched videos restart from the beginning.
  * 再生画面から戻った時に、一覧の進捗バーと「前回の続き」カードを更新。 / Progress bars and the "last played" card refresh when returning from the player.
- **UI修正 / UI Fixes**:
  * 再生画面のタイトルがステータスバーに重なり、再生ボタンが画面下で切れる問題を修正。 / Fixed the title overlapping the status bar and the play button being clipped at the bottom.
  * 再生開始直後のコントロールも3秒後に自動で隠れるように。 / Controls shown at launch now auto-hide after 3 seconds.
- **SMB / その他 / SMB & Misc**:
  * パスワード等に `@ : / #` を含むSMB認証情報でURLが壊れる問題を修正。 / Fixed SMB credentials containing `@ : / #` breaking the share URL.
  * Gradle Wrapper を追加し、コミットされていたビルド成果物 (`app/build`) を管理対象から除外。 / Added the Gradle Wrapper and stopped tracking the committed `app/build` output.

### v1.2.16 (2026-05-08)
- **ボタン操作の反応性向上 / Improved Button Responsiveness**:
  * 再生・一時停止、次へ、前へボタンのタッチ有効範囲を大幅に拡大。 / Significantly expanded touch targets for Play/Pause, Next, and Previous buttons.
  * ボタン押下時に「沈み込む」アニメーションを追加し、視覚的なフィードバックを強化。 / Added "sink-in" scale animation on touch for enhanced visual feedback.
  * 誤操作によるコントロール非表示を防ぐため、ボタン周囲の判定を最適化。 / Optimized hit detection around buttons to prevent accidental UI hiding.

### v1.2.15 (2026-05-08)
- **デバッグとクリーンアップ / Debug & Cleanup**:
  * 未使用コードの削除とビルド警告の解消。 / Removed unused code and resolved build warnings.
  * 全体的な動作安定性の向上。 / Improved overall stability.

### v1.2.14 (2026-05-08)
- **「白い四角」不具合の根本解決 / Final Fix for "White Square" Bug**:
  * PNG形式のアイコンを廃止し、Android標準のベクター形式（XML）に完全に差し替え。 / Replaced PNG icons with standard Android Vector Drawables (XML).
  * これにより、一部の端末でアイコンが白い四角形で表示される問題が完全に解消されました。 / This completely resolves the issue where icons appeared as white squares on some devices.
  * ホワイトティントを再適用し、すべてのボタンのデザインを統一。 / Re-applied white tint for a unified design across all buttons.

### v1.2.13 (2026-05-08)
- **ジェスチャー操作の改善 / Gesture Responsiveness Improvements**:
  * 音量と輝度調整の感度を大幅に改善。 / Significantly improved sensitivity for volume and brightness adjustments.
  * スクロール中の計算ロジックを刷新し、指の動きに正確に追従するように修正。 / Refined calculation logic to accurately track finger movement.
  * 画面の端から端までスワイプすることで全範囲を調整可能に。 / Full range adjustment possible by swiping across the screen height.

### v1.2.12 (2026-05-08)
- **アイコン表示の修正 / Icon Visibility Fixes**:
  * 一部のボタン（字幕、ロック、アスペクト比、ABループ）が「白い四角」として表示される不具合を修正。 / Fixed bug where some buttons appeared as "white squares".
  * PNG形式のアイコンに対する不適切なカラーティントの設定を解除しました。 / Removed incorrect color tints from PNG-based icons.

### v1.2.11 (2026-05-08)
- **イマーシブモード（フルスクリーン）の対応 / Immersive Mode Support**:
  * 動画再生中にナビゲーションバーとステータスバーを自動的に非表示にする機能を追加。 / Automatically hide navigation and status bars during playback.
  * 画面端からのスワイプで一時的にシステムバーを表示可能。 / System bars can be shown temporarily by swiping from the edge.
- **UI表示バグの修正 / UI Visibility Fixes**:
  * タップ時にコントロールボタンが表示されない（二重トグル）不具合を修正。 / Fixed bug where control buttons wouldn't show due to double-toggling.
  * 再生・一時停止ボタン等に明示的なホワイトカラーのティントを適用し、視認性を向上。 / Applied explicit white tints to player buttons for better visibility.
  * 画面ロック中にタップしても即座にロック解除されないようロジックを改善。 / Improved lock logic to prevent accidental unlocking.


### v1.2.7 (2026-04-25)
- **YouTube風操作の追加 / YouTube-style Gestures**:
  * 画面長押しで **2.0倍速再生**（指を離すと戻る）。 / Long press for **2.0x playback speed** (restores on release).
  * 左右ダブルタップで **10秒スキップ** (進む/戻る)。 / Double tap on left/right for **10s skip** (forward/backward).
  * 視覚的なフィードバック（倍速インジケーター、スキップアイコン）を追加。 / Added visual feedback (speed indicator, skip icons).
- **SMB 再生ロジックの修正 / SMB Playback Fix**:
  * `SmbDataSource` の移譲不備を修正し、ストリーミングが途切れる問題を解消。 / Fixed delegation in `SmbDataSource` to resolve streaming issues.
- **バグ修正 / Bug Fixes**:
  * `FolderListFragment` の構文エラーを修正。 / Fixed syntax error in `FolderListFragment`.
  * `PlayerActivity` のリポジトリ参照を最新化。 / Updated repository references in `PlayerActivity`.

### v1.2.6 (2026-04-24)
- **SMB対応とハードウェア最適化 / SMB Support & HW Optimization**:
  * `jcifs-ng` による SMBv2/v3 ストリーミング再生に対応。 / Added SMBv2/v3 streaming support via `jcifs-ng`.
  * ハードウェアデコーダーを優先し、高ビットレート動画の再生を安定化。 / Prioritized HW decoders for stable high-bitrate playback.
  * ネットワーク遅延に対応するためバッファサイズを拡張。 / Expanded buffer sizes for network latency.

### v1.2.5
- Xiaomi端末での画面消灯・スリープ対策を強化 (Enforced screen timeout prevention for Xiaomi devices)
- `FLAG_KEEP_SCREEN_ON`をWindowレベルで適用し、再生中の画面消灯を抑制
- ドキュメントの更新（ビルド手順とトラブルシューティング）

### v1.2.4 (2026-04-24)
- **画面消灯・減光の防止強化 / Enhanced Prevention of Screen Timeout & Dimming**:
  - `FLAG_KEEP_SCREEN_ON` をWindowに追加し、Xiaomi端末等での自動減光を抑制。 / Added `FLAG_KEEP_SCREEN_ON` to the Window to prevent automatic dimming on Xiaomi devices.
  - CPU WakeLockの実装により、スリープによる中断を防止。 / Implemented CPU WakeLock to prevent interruption by system sleep.
  - リピート再生・シャッフル再生機能を追加。 / Added Repeat and Shuffle playback modes.
  - おやすみタイマー機能を追加。 / Added Sleep Timer functionality.

### v1.2.3 (2026-04-24)
- **再生継続の改善 / Improved Continuity**:
  - 再生中に画面が自動消灯しないよう `keepScreenOn` を有効化。 / Enabled `keepScreenOn` to prevent automatic screen timeout during playback.
- **ドキュメントの多言語化 / Bilingual Documentation**:
  - READMEと技術仕様書に英語併記を追加。 / Added English translations to README and technical specs.

### v1.2.2 (2026-04-24)
- **バックグラウンド再生の安定化 / Background Stability**:
  - `ExoPlayer` の `WakeMode` 有効化、`MediaSession` の改善など。 / Enabled `WakeMode`, improved `MediaSession`, etc.
- **UI/UX 改善 / UI/UX Improvements**:
  - 再生画面の背景色を黒に固定。 / Fixed player background color to black.

## 📜 ライセンス / License

このプロジェクトは MIT ライセンスの下で公開されています。
This project is licensed under the MIT License.

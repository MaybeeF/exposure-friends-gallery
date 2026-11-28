# 📸 Exposure Friends Gallery

**Capture. Share. Remember.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green)
![NeoForge](https://img.shields.io/badge/Modloader-NeoForge-orange)
![Java](https://img.shields.io/badge/Java-21-red)
![Version](https://img.shields.io/badge/Version-0.10.0-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)
![Status](https://img.shields.io/badge/Status-Beta-purple)

Exposure Friends Gallery is an unofficial addon for Exposure and Exposure Catalog that brings a social media-inspired photo-sharing experience directly into Minecraft.

Share your adventures, discover your friends' photos, and create unforgettable memories together.

## ✨ Features

### 📷 Shared Photo Gallery

- Shared multiplayer photo gallery.
- No operator permissions required.
- Sort by newest, oldest, or most liked.
- Filter photos by photographer.
- Photographer avatars on photo thumbnails.
- Like counts on photo thumbnails.
- Personal favorites collection.

### ❤️ Social Photo Viewer

- Social media-inspired interface.
- Large photo preview with an integrated information sidebar.
- Custom photo titles and descriptions.
- Photographer-only editing permissions.
- Like and unlike photos.
- Double-click photos to like them.
- View players who liked each photo.
- Post and read comments.
- Photography timestamps and coordinates when available.
- Scrollable comments.
- Light and dark themes.
- Distraction-free photo viewing mode.

### 👤 Player Avatars

- Photographer avatars on thumbnails and filters.
- Player avatars alongside comments and likes.
- Offline skin retrieval and caching.
- Default Minecraft skins as a fallback.

### 🔔 Notifications

- New photo notifications.
- Customizable notification visibility.

### 💾 PNG Export

- Direct export to the Minecraft screenshots folder.
- Automatic filenames based on timestamps and titles.
- Duplicate filename protection.
- Quick access to the destination folder.

## 🎮 Default Keybindings

| Key | Action |
|---|---|
| P | Open photo gallery |
| Enter | Photo details |
| Space | Like / Unlike |
| Middle Mouse Button | Export PNG |
| F | Toggle favorite |
| T | Toggle timestamps |
| 1 | Sort photos |
| 2 | Filter photographer |
| 3 | Filter favorites |
| 4 | Toggle notifications |

All keybindings can be customized through Minecraft's controls menu.

## 🌐 Localization

Includes 31 locale files covering English, Japanese, Simplified Chinese, Traditional Chinese, German, Spanish, Russian, French, Portuguese, Korean, Italian, Turkish, Indonesian, Hindi, Arabic, Vietnamese, and regional variants.

The interface automatically follows Minecraft's language settings.

## 📦 Requirements

| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.267 (tested environment) |
| Java | 21 |
| Exposure | 1.9.21 |
| Exposure Catalog | 1.1.2 |

Required mods:

- [Exposure](https://www.curseforge.com/minecraft/mc-mods/exposure)
- [Exposure Catalog](https://www.curseforge.com/minecraft/mc-mods/exposure-catalog)

## 🔧 Installation

1. Install NeoForge for Minecraft 1.21.1.
2. Install Exposure and Exposure Catalog.
3. Place Exposure Friends Gallery in your mods folder.
4. For multiplayer, install the addon on both the host/server and participating clients.
5. Launch Minecraft and press P to open the gallery.

Back up your world before installing or updating the addon.

## 🛠️ Build from Source

Requirements:

- JDK 21
- Gradle 8.10.2
- Exposure 1.9.21 JAR
- Exposure Catalog 1.1.2 JAR

Clone or download this repository.

Create a `libs` directory in the project root and place both dependency JARs inside it.

On Windows, run:

`build.bat`

Alternatively, run:

`gradle build`

The compiled JAR will be generated in `build/libs`.

Third-party dependency JARs are not distributed with this repository.

## ⚠️ Known Limitations

- This project is currently in beta.
- Offline skin retrieval may fail for unknown or unavailable player profiles.
- Older photo records or comments without recoverable player UUIDs may display default skins.
- Skin caches are stored locally on each client.
- Compatibility with other mods and GUI scales may vary.
- Not all supported locales have been individually verified in-game.

## 🔒 Data & Privacy

Player skin retrieval uses Minecraft's skin services.

Cached profile properties are stored locally in:

`config/friendsgallery-skins.properties`

Player identity information used by the gallery is recorded in the world's:

`friendsgallery-avatars.properties`

## 🐛 Issues & Feedback

Bug reports, suggestions, and feature requests are welcome.

Please include your Minecraft version, NeoForge version, addon version, and relevant logs when reporting an issue.

[GitHub Issues](https://github.com/MaybeeF/exposure-friends-gallery/issues)

## 📄 License

This addon's original code is intended to be distributed under the MIT License. See the LICENSE file for details.

Third-party dependencies remain subject to their respective licenses.

## 🤝 Credits

- Exposure and Exposure Catalog by their respective developers.
- Developed with AI assistance and manually tested in Minecraft.

This is an unofficial addon and is not affiliated with the original Exposure developers or Mojang.

---

# 🇯🇵 日本語

**撮る。共有する。思い出を残す。**

Exposure Friends Galleryは、ExposureとExposure Catalogを拡張し、Minecraft内で写真共有SNSのような体験を楽しめる非公式アドオンです。

## ✨ 主な機能

### 📷 写真共有ギャラリー

- マルチプレイでの写真共有。
- OP権限不要。
- 新着順・古い順・人気順の並び替え。
- 撮影者別の絞り込み。
- サムネイルへの撮影者アイコン表示。
- いいね数の表示。
- お気に入りコレクション。

### ❤️ SNS風写真閲覧画面

- 写真の拡大表示と情報パネルを統合。
- タイトル・概要欄の追加。
- 撮影者本人のみ編集可能。
- いいね・取り消し。
- ダブルクリックでいいね。
- いいねしたプレイヤーの一覧表示。
- コメントの閲覧・投稿。
- 撮影日時・座標の表示。
- コメントのスクロール。
- ライトモード・ダークモード。
- 情報パネルを非表示にできる写真鑑賞モード。

### 👤 プレイヤーアイコン

- サムネイルや撮影者フィルターへのアイコン表示。
- コメント投稿者・いいねしたプレイヤーのアイコン表示。
- オフラインプレイヤーのスキン取得。
- スキンのキャッシュ機能。
- 取得失敗時のデフォルトスキン表示。

### 🔔 通知機能

- 新着写真の通知。
- 通知のON／OFF切替。

### 💾 PNG画像保存

- screenshotsフォルダへの直接保存。
- 撮影日時・タイトルによるファイル名の自動生成。
- 同名ファイルの上書き防止。
- 保存先フォルダへのクイックアクセス。

## 🎮 デフォルト操作方法

| キー | 操作 |
|---|---|
| P | 写真ギャラリーを開く |
| Enter | 写真詳細 |
| Space | いいね・取り消し |
| マウス中央ボタン | PNG保存 |
| F | お気に入り登録・解除 |
| T | 撮影日時の表示切替 |
| 1 | 並び替え |
| 2 | 撮影者の絞り込み |
| 3 | お気に入り一覧 |
| 4 | 通知の切替 |

すべての操作キーはMinecraft標準の設定画面から変更できます。

## 🌐 多言語対応

日本語・英語・中国語・ドイツ語・スペイン語・ロシア語・フランス語・ポルトガル語・韓国語など、地域別設定を含む31種類の言語ファイルを収録しています。

Minecraftの言語設定に合わせて自動で切り替わります。

## 📦 対応環境

- Minecraft 1.21.1
- NeoForge 21.1.267（動作確認環境）
- Java 21
- Exposure 1.9.21
- Exposure Catalog 1.1.2

## 🔧 導入方法

1. NeoForgeを導入。
2. ExposureとExposure Catalogを導入。
3. Exposure Friends Galleryをmodsフォルダへ追加。
4. マルチプレイの場合はホスト・サーバー側と参加プレイヤー側の両方に導入。
5. Minecraftを起動し、Pキーでギャラリーを開く。

導入・更新前にワールドのバックアップを推奨します。

## 🛠️ ソースコードからのビルド

必要な環境：

- JDK 21
- Gradle 8.10.2
- Exposure 1.9.21
- Exposure Catalog 1.1.2

リポジトリをダウンロードし、プロジェクト直下にlibsフォルダを作成してください。

ExposureとExposure CatalogのJARファイルをlibsフォルダに入れ、build.batを実行してください。

または、gradle buildコマンドを実行してください。

生成されたJARはbuild/libsフォルダに保存されます。

依存MODのJARはこのリポジトリには含まれていません。

## ⚠️ 既知の制限・注意事項

- 現在はベータ版です。
- オフライン時のスキン取得に失敗する場合があります。
- UUIDを復元できない過去の写真・コメントでは、デフォルトスキンが表示される場合があります。
- スキンキャッシュはクライアントごとに保存されます。
- 他MODとの互換性やGUIスケールによって表示が異なる場合があります。
- すべての言語のゲーム内動作を個別に検証したわけではありません。

## 🔒 データ・プライバシー

スキン取得にはMinecraftのスキンサービスを利用します。

スキン情報のキャッシュはクライアント側のconfig/friendsgallery-skins.propertiesに保存されます。

ギャラリーで使用するプレイヤー識別情報はワールド内のfriendsgallery-avatars.propertiesに記録されます。

## 🐛 不具合報告・ご要望

不具合報告・機能追加のご要望などはGitHub Issuesからお願いします。

不具合報告時には、Minecraft・NeoForge・本MODのバージョンと関連ログを添えてください。

[GitHub Issues](https://github.com/MaybeeF/exposure-friends-gallery/issues)

## 📄 ライセンス

本アドオンの独自コードはMITライセンスでの配布を予定しています。

依存MODには、それぞれのライセンスが適用されます。

## 🤝 クレジット

- ExposureおよびExposure Catalogの開発者の皆様。
- AIによる開発支援およびMinecraft内での手動動作検証。

本MODは非公式アドオンであり、Exposureの公式開発者やMojangとは関係ありません。

---

**Minecraftでの冒険を、みんなの思い出に。**

Made by MaybeeF

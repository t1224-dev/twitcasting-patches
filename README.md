# ツイキャス弾幕 Morphe patches

## ❓ About

ツイキャス（TwitCasting）のライブコメントを、ニコニコ動画のように動画の上へ流す Morphe パッチです。

コメントはアプリ自身が受信しているものをそのまま使うので、追加のログインや通信はなく、合言葉付き・メンバー限定の配信でも表示されます。対象はライブ視聴のみで、録画（アーカイブ）は変わりません。

本家と共存させる場合は、Morphe の汎用「Clone app」パッチでパッケージ名を変え、このリポジトリの「ツイキャス-Next app name」パッチで名前を変えてください。クローン側では通知・課金などパッケージ名や署名に紐付く機能が動かない場合があります。

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/t1224-dev/twitcasting-patches

<a href="https://morphe.software/add-source?github=t1224-dev/twitcasting-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->

<!-- Do not modify this section by hand. The patch list is generated when release.yml creates a new release.
     
     This section shows one row for each app. The details of each patch are in PATCHES.md,
     which is generated at the same time.

     If you wish to manually keep this list updated then remove the PATCHES_START and PATCHES_END 
     comment blocks entirely. -->

#### A list of your patches will automatically be shown here after your first patches release is created.

&nbsp;

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`

## 📜 License

TwitCasting danmaku patches are licensed under the [GNU General Public License v3.0](LICENSE)

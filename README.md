# Playgram Auto (Android 5.1.1 対応)

Playgram のタイピングを自動入力する Android アプリです。
WebView 内で Playgram を開き、表示されている問題を読み取って、ローマ字に変換して自動入力します。
Android 5.1.1 (API 22) 以上で動作する想定です。

## 特徴

- Android 端末だけで動作します (PC や USB 接続は不要)
- 画面下の「起動 / 停止」ボタンで操作できます
- スライダーで入力間隔を調整できます (0.01〜0.20 秒)
- ひらがな・カタカナをローマ字に変換します
- 本物のキーイベントを WebView に送って入力します
- 同じ問題を 5 回続けて検出した場合や、問題が取得できない状態が続いた場合は、自動で停止してページを開き直します

## APK のビルド方法 (Android Studio 不要)

1. このプロジェクトを GitHub のリポジトリに push します。
2. リポジトリの「Actions」タブを開き、「Build APK」を実行します。(push 時にも自動で実行されます)
3. ビルド完了後、Artifacts の `PlaygramAuto-apk` から `app-debug.apk` をダウンロードします。

## インストール方法

1. ダウンロードした `app-debug.apk` を Android 端末に転送します。
2. 端末の設定で「提供元不明のアプリ」のインストールを許可します。
3. APK ファイルを開いてインストールします。

## 使い方

1. アプリを起動すると、Playgram のページが表示されます。
2. 必要に応じてログインし、プレイ画面 (問題が表示される画面) を開きます。
3. 画面下の「起動 (Start)」ボタンを押すと、自動入力が始まります。
4. 「停止 (Stop)」ボタンで止められます。
5. スライダーで入力間隔を調整できます。左ほど速く、右ほど遅くなります。

## 注意事項

- 古い WebView では、サイトが正しく動かないことがあります。Play ストアで「Android System WebView」を最新に更新してください。
- Playgram の HTML 構造 (`.phonetic` など) が変更されると、問題文を読み取れなくなります。
- 漢字の読み変換は行いません。`.phonetic` に表示されるひらがなの読みを元にローマ字へ変換します。
- 動作しない場合は、画面下のログ表示の内容を確認してください。
- このアプリは学習・検証目的で作成したものです。利用するサービスの利用規約を確認し、自己責任で使用してください。

## プロジェクト構成

- `app/src/main/java/jp/example/playgramauto/MainActivity.java` : 画面、メインループ、キー入力
- `app/src/main/java/jp/example/playgramauto/Romaji.java` : ひらがな・カタカナからローマ字への変換
- `app/src/main/AndroidManifest.xml` : アプリの設定
- `.github/workflows/build.yml` : GitHub Actions でのビルド設定

## 動作環境

- Android 5.1.1 (API 22) 以上
- インターネット接続
- Android System WebView (最新版を推奨)
# ColorDisp

全画面で単色を表示するシンプルな Android アプリ（ディスプレイの色テスト・ドット抜け確認・照明代わりなど）。

## APK ダウンロード

- **[最新の APK をダウンロード (ColorDisp-debug.apk)](https://github.com/shoshosho-tech/color-disp/releases/latest/download/ColorDisp-debug.apk)**
- [GitHub Releases ページ](https://github.com/shoshosho-tech/color-disp/releases/latest)
- [GitHub Actions ビルド履歴 (Artifacts)](https://github.com/shoshosho-tech/color-disp/actions)

> ※ 最初のビルドが完了するまではリンクが 404 になる場合があります。数分後に [Actions](https://github.com/shoshosho-tech/color-disp/actions) の完了を確認してからアクセスしてください。

## 主な機能

- **全画面単色表示（Immersive Mode）**: 画面タップで操作パネルとシステムバー（ステータスバー・ナビゲーションバー）の表示/非表示を切り替えられます。
- **プリセットカラー & 左右スワイプ切り替え**: 白・黒・赤・緑・青・シアン・マゼンタ・イエロー・電球色などをワンタップまたは左右スワイプで切り替えられます。
- **RGB スライダー & HEX 入力**: R/G/B の 0〜255 調整、および `#RRGGBB` の直接入力に対応しています。
- **アプリ内明るさ調整**: システム設定とは別に画面輝度を 5%〜100%（または Auto）で調整可能。
- **画面常時点灯（Keep screen on）**: 照明やテスト中に画面が自動消灯しないよう維持できます。

## APK のビルド方法（GitHub Actions）

`main` ブランチへプッシュすると [.github/workflows/android.yml](.github/workflows/android.yml) が自動実行され、最新の `ColorDisp-debug.apk` が [Releases (latest)](https://github.com/shoshosho-tech/color-disp/releases/latest) と Actions Artifacts に公開されます。

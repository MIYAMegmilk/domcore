# DomCore

本番の hub / main / sigen で稼働している自作プラグイン。
**ランダム武器と鑑定システム。**

`DomCore-1.1.jar` の**ソースが失われていた**ため、2026-08-06 に逆コンパイルから復元した。

## 何をするプラグイン

| 機能 | 実装 |
|---|---|
| 武器のランダム生成と品質 | `QualityManager` / `RandomWeaponManager`。C / B / A / S / SS / SSS の6段階 |
| 鑑定 | `AppraisalManager` / `AppraisalInventory` / `AppraisalProcessTask`。村人NPCに話しかけて GUI で鑑定。**鑑定料は Vault 経由でお金を取る**（既定 5,000円） |
| 武器ショップ | `WeaponShopInventory` / `WeaponShopListener`。ユニーク武器の販売 |
| 装備の効果 | `EffectManager` / `ArmorEffectListener` / `ToolEffectListener` / `RangedEffectListener` / `DamageListener` |
| 統計 | `StatManager` / `PDCManager`。キル数・破壊数・耕した数などをアイテムの PDC に記録 |
| サンドバッグ | `SandbagManager` / `SandbagListener`。アーマースタンドを設置してダメージ確認 |

品質の出現率（`config.yml` 既定）:

| C | B | A | S | SS | SSS |
|---|---|---|---|---|---|
| 50% | 34.39% | 15% | 0.5% | 0.1% | 0.01% |

## 構成

```
domcore/
  src/main/java/net/domcore/     40ファイル
  src/main/resources/            plugin.yml / config.yml（元 jar から取り出したもの）
```

パッケージは `net.domcore`。他リポジトリと違い `com.syatiku` 系ではない。

## ビルド

**ビルド定義（Gradle / build.sh）はまだ無い。** 復元時は次のコマンドでビルドした。

```bash
D=<このリポジトリ>/domcore
CP=$(ls ../NationSystem/libs/*.jar | tr '\n' ':')\
/opt/minecraft/libraries/com/google/guava/guava/33.3.1-jre/guava-33.3.1-jre.jar:\
/opt/minecraft/libraries/org/joml/joml/1.10.8/joml-1.10.8.jar

javac -encoding UTF-8 --release 21 -nowarn -cp "$CP" -d <out> $(find $D/src/main/java -name "*.java")
cp $D/src/main/resources/* <out>/
(cd <out> && jar cf DomCore-1.1.jar .)
```

**paper-api だけでは足りない。** `guava`（`com.google.common.collect.Multimap`）と
`joml`（`org.joml`）が要る。どちらも Paper/Purpur 本体に同梱されているもので、
`/opt/minecraft/libraries/` から取れる。

## 復元の正確さ

元 jar とコンパイル結果を `javap` で全クラス比較し、**シグネチャ差分 0行 / クラス数 49 で一致**を確認済み。
`PDCManager` については逆アセンブル（`javap -c`）まで完全一致することも確認した。

## 逆コンパイラ由来の崩れを直した箇所

CFR 0.152 の出力はそのままではコンパイルできず、9ファイル・100件のエラーがあった。
**挙動は変えず、逆コンパイラが壊した部分だけを元の意味に戻してある。**

| ファイル | 直した内容 |
|---|---|
| `PDCManager` | `PersistentDataContainer.set` の余分な `(Object)` キャスト29件。`(Object)1` は `(byte)1` に戻す必要があった |
| `DamageListener` | 1つの変数スロットに複数の型（Entity / ItemStack など）が同居していたのを分離 |
| `RangedEffectListener` | 同上（Vector / Player / LivingEntity の混同） |
| `RandomWeaponManager` | 未宣言の一時変数 `var5_5` / `var7_7` を `double` として補完。`Multimap` の raw 型に型引数を復元 |
| `SandbagListener` | `entity` に Entity と Player が同居していたのを分離 |
| `WeaponShopListener` | `humanEntity` に ItemStack が代入されていたのを分離 |
| `CraftingListener` | ラムダ内の変数名が外側と衝突 |
| `AppraisalProcessTask` | `HashMap` 決め打ちを `Map` に（三項演算子の一方が `Map.of`） |
| `WeaponShopInventory` | `lore()` の要素型 `TextComponent` → `Component` |
| `LoreManager` | `ArrayList<Object>` → `List<String>`（`ArrayList` で宣言するとラムダの引数型が元とずれる） |
| `ToolEffectListener` | 匿名クラスの `new BukkitRunnable(this)` → `new BukkitRunnable()` |

**変数名は `var5_5` のような機械的な名前のまま残してある**箇所がある。
無理に改名すると挙動を変えるリスクがあるため。

## 注意

- **GUI とお金を両方扱う**（鑑定料、武器ショップ）。dupe や経済バグの温床になりうる箇所なので、
  手を入れるときは支払いと配布の順序に注意すること
- 元 jar は `plugin_jar/dev-sync-20260803/DomCore-1.1.jar`。
  sha256 `dfee24b5f9f582b3…` で本番3台と一致することを確認済み
- 開発サーバー側は **1.0** で、本番の 1.1 とはバージョンが違う

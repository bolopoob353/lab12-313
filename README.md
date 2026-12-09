### Лаборатори: 12 Загварт суурилсан тест ба мини model checker 

Оюутны нэр: Ё.Болормаа
Оюутны код: B222270050

## Орчин
bolopoo@Ubuntu:~/lab12-fsm$ java -version
openjdk version "17.0.21.0.3" 2026-10-24
OpenJDK Runtime Environment (build 17.0.21.0.3+1-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.0.3+1-1-26.04.1-Ubuntu, mixed mode, sharing)

bolopoo@Ubuntu:~/lab12-fsm$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.21.0.3, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-42-generic", arch: "amd64", family: "unix"

## Алхам 1: Mermaid
```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [true] / hasCoin=true
    IDLE --> IDLE : ejectCoin [false] / ignore
    IDLE --> IDLE : turnCrank [false] / ignore
    IDLE --> IDLE : refill(n) [n>0] / gumballs+=n

    READY --> READY : insertCoin [false] / return extra coin
    READY --> IDLE : ejectCoin [true] / hasCoin=false
    READY --> IDLE : turnCrank [gumballs>1] / dispense
    READY --> SOLD_OUT : turnCrank [gumballs==1] / dispense
    READY --> READY : refill(n) [n>0] / gumballs+=n

    SOLD_OUT --> SOLD_OUT : insertCoin [false] / return coin
    SOLD_OUT --> SOLD_OUT : ejectCoin [false] / ignore
    SOLD_OUT --> SOLD_OUT : turnCrank [false] / ignore
    SOLD_OUT --> IDLE : refill(n) [n>0] / gumballs+=n
    
```



## Алхам 2: Хэсэг В
| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0a | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positive_toIdle` |
| 0b | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zero_toSoldOut` |
| 1 | IDLE | insertCoin | – | READY | `idle_insertCoin_toReady` |
| 2 | IDLE | ejectCoin | – | IDLE | `idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | – | IDLE | `idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_addsGumballs` |
| 5 | READY | insertCoin | – | READY | `ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | – | IDLE | `ready_ejectCoin_toIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_manyLeft_toIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastOne_toSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | – | SOLD_OUT | `soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | – | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | – | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_toIdle` |
| R0 | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | `refill_nonPositive_ignored` |

`results/mvn-test-B.txt`: **Tests run: 16, Failures: 1, Errors: 0, Skipped: 0**

### Улаан болсон тест
Тест `ready_turnCrank_lastOne_toSoldOut` унасан. Үүнийг `assertFalse(m.hasCoin())`
assert барьсан: сүүлчийн бохийг гаргаад SOLD_OUT болсны дараа `hasCoin` нь
`true` хэвээр байсан (expected false, but was true).

### Юу батлав, юу баталж чадаагүй 

Ногоон 15 тест нь шилжилт бүр тусдаа, шинэ машинаас нэг event-ийн дараа спецификацтай таарч байгааг баталсан. Харин event-үүдийн урт дараалал, хослолын дараа инвариантууд хадгалагдах эсэхийг эдгээр тест баталж чадахгүй. Нэг алдаа ч гэсэн зөвхөн би `hasCoin`-ийг assert хийхээр сонгосон учраас илэрсэн: тэр assert байгаагүй бол бүх тест ногоон байх байсан.

## Хэсэг C: Bounded model checker

`ExplorerTest.java` нь 4 event (insertCoin, ejectCoin, turnCrank, refill(2)), эхний бохь {0, 1, 3}, гүн 0..5 хүртэлх бүх дарааллыг шалгаж I1, I2, I3 инвариантыг тус бүр дээр шалгана. Гүнийг 0, 1, 2, … гэж өсгөдөг тул олдсон эхний зөрчил нь хамгийн богино.


`results/checker-bug.txt`:
- Шалгасан дараалал: 4095
- Зөрчилтэй дараалал: 196
- Хамгийн богино сөрөг жишээ: initial=1, [insertCoin, turnCrank], I3 зөрчигдсөн

### Хэсэг B яагаад үүнийг барьсан бэ

Хэсэг B-ийн тестүүд энэ алдааг барьсан: `ready_turnCrank_lastOne_toSoldOut` дахь `assertFalse(m.hasCoin())` нь checker-ийн сөрөг жишээтэй яг ижил хослол (нэг бохьтой машин, `insertCoin`, `turnCrank`) дээр унасан. Хоёр арга нэг алдааг олсон ч ялгаатай. Тест нь надад алдааг урьдчилан таамаглаж `hasCoin` assert бичихийг шаардсан бол checker нь инвариантыг бүх дараалал дээр автоматаар шалгадаг тул assert бичсэн эсэхээс үл хамааран олно. Мөн checker нь нэг алдаа 196 өөр дараалалд илрэхийг харуулсан.


## Хэсэг D: Алдааг засах

### Алдаа

`turnCrank()` дотор `hasCoin = false` нь зөвхөн `gumballs > 0` салаанд хийгдэж, сүүлчийн бохийг гаргаад SOLD_OUT болох салаанд мартагдсан байсан. Үр дүнд SOLD_OUT төлөвт `hasCoin == true` үлдэж, I3 (`hasCoin == true <=> state == READY`) зөрчигдсөн.

### Засварын diff (`git diff Starter HEAD -- src/main`)

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

### Регресс тест

`regression_insertCoin_turnCrank_fromOne_clearsCoin` тест нь сөрөг жишээний дарааллыг (`initial=1`, `insertCoin`, `turnCrank`) давтана.
- Засварын өмнө улаан: `results/mvn-test-regression-red.txt`, **Tests run: 17, Failures: 2** (регресс тест ба Хэсэг B-ийн `ready_turnCrank_lastOne_toSoldOut`, хоёулаа ижил алдаа).
- Засварын дараа ногоон: `results/mvn-test-final.txt`, **Tests run: 18, Failures: 0, Errors: 0** (16 шилжилтийн тест, 1 регресс, 1 ExplorerTest).

### Checker (засварын дараа)

`results/checker-clean.txt`: шалгасан дараалал **4095**, зөрчилтэй дараалал **0**, сөрөг жишээ байхгүй.

### «Гүн 5-д зөрчилгүй» нь «алдаагүй» гэсэн баталгаа мөн үү?

Үгүй. Энэ нь зөвхөн 4 event, эхний бохь {0, 1, 3}, `refill(2)` нэг утга, гүн ≤ 5 хүрээнд I1-I3 хадгалагдаж байгааг баталсан. Гүн 6 ба түүнээс дээш, өөр `refill(n)` эсвэл өөр эхний бохь дээр л илрэх алдаа үлдэж болно. Мөн checker зөвхөн I1-I3-ыг шалгадаг тул спецификацид бичигдээгүй шинж чанар (жишээ нь `dispensed` зөв тоологдох эсэх) шалгагдаагүй.

## Дүгнэлт

Загвараас гаргасан тестүүд шилжилт бүрийг тусад нь, ойлгомжтой нэртэйгээр хамарсан бөгөөд 13 шилжилтийн хамрах хүрээг баталгаатай болгосон. Гэхдээ тэдгээр нь зөвхөн миний бичсэн assert-ийн хэмжээнд л алдаа барьдаг: `hasCoin` assert-ийг орхисон бол алдаа илрэхгүй байсан. Инвариант шалгалт нь өөр төрлийн баталгаа өгсөн: бүх богино дарааллыг автоматаар туулж, I1-I3 хэзээ ч зөрчигдөхгүй гэдгийг шалгаж, хамгийн богино сөрөг жишээг гаргаж өгсөн. Тест нь "энэ шилжилт зөв үү" гэж асуудаг бол checker нь "ямар ч дарааллын дараа энэ шинж чанар үнэн үү" гэж асуудаг, тиймээс хоёр арга бие биеийг нөхдөг. Харин миний checker-ийн хүрээ нарийн: 4 event, гүн 5, нэг машин, зөвхөн I1-I3. TLA+ шиг багаж Хэсэг C-г "том" болгодог: төлөвийн орон зайг бүхэлд нь хайж (давтагдсан төлөвийг дахин шалгалгүй) гүнгийн хязгааргүйгээр шалгаж чаддаг. Мөн зэрэгцээ ажиллах олон процесс, мөн "заавал хэзээ нэг цагт нэг зүйл болно" гэсэн liveness шинж чанарыг шалгадаг, миний 30 мөр код үүнийг хийж чадахгүй. Энэ лаборатор дээр би тест ба баталгаажуулалтын ялгааг хоёуланг нь мэдэрсэн: тест нь алдааг барьсан ч, тэр алдааг ямар ч дарааллаар бүхэлд нь хайж олсон нь checker байсан.

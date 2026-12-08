### Лаборатори: 12 Загварт суурилсан тест ба мини model checker 

Оюутны нэр: Ё. Болормаа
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


## Хэсэг C: Bounded model checker

`ExplorerTest.java` нь 4 event (insertCoin, ejectCoin, turnCrank, refill(2)),
эхний бохь {0, 1, 3}, гүн 0..5 хүртэлх бүх дарааллыг шалгана.

`results/checker-bug.txt`:
- Шалгасан дараалал: 4095
- Зөрчилтэй дараалал: 196
- Хамгийн богино сөрөг жишээ: initial=1, [insertCoin, turnCrank], I3 зөрчигдсөн

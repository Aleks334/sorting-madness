# Projekt Sorting Madness
![Java CI](https://github.com/Aleks334/sorting-madness/actions/workflows/ci.yml/badge.svg)

Aplikacja służąca do sortowania zbiorów danych różnymi algorytmami. Ma pomóc użytkownikowi w ocenie, która metoda może się najlepiej sprawdzić w konkretnych przypadkach oraz, oczywiście, w uporządkowaniu danych. Dane liczbowe są sortowane standardowo, natomiast tekstowe - leksykograficznie. Należy zaimplementować co najmniej 6 różnych metod sortowania. Aplikacja będzie dostępna poprzez GUI, a także jako zdalne API, dzięki czemu można zintegrować z istniejącymi narzędziami.

## Format JSON API sortowania

Żądanie opisuje wspólny zbiór danych oraz listę nazw algorytmów, które mają go
posortować (`SortRequest`). Pole `data` zawiera liczby lub teksty; w jednym
żądaniu należy używać jednego rodzaju danych. Nazwy algorytmów zostaną ustalone
przy implementacji algorytmów; poniższe nazwy są przykładowe.

```json
{
  "data": [3, 1, 2],
  "algorithms": ["bubble", "quick"]
}
```

Odpowiedź (`SortResponse`) zawiera jeden posortowany zbiór `data` oraz listę
`timings` z nazwą i czasem każdego algorytmu (`AlgorithmTiming`). Czas `timeMs`
jest podany w milisekundach, z częścią ułamkową dla pomiarów poniżej 1 ms.
Kolejność pomiarów odpowiada kolejności algorytmów w żądaniu. Każdy algorytm
powinien otrzymać osobną kopię tych samych danych wejściowych.

```json
{
  "data": [1, 2, 3],
  "timings": [
    { "algorithm": "bubble", "timeMs": 0.125 },
    { "algorithm": "quick", "timeMs": 0.042 }
  ]
}
```

Dla tekstów pole `data` może mieć np. wartość `["kot", "ala", "dom"]`,
a w odpowiedzi `["ala", "dom", "kot"]`. Liczby są sortowane rosnąco,
a teksty leksykograficznie.

## Endpoint sortowania

`POST /api/sort` przyjmuje i zwraca `application/json` w powyższym formacie.
Pomiar czasu obejmuje wyłącznie wywołanie algorytmu, bez kopiowania danych
i serializacji JSON.

Implementacje algorytmów powinny implementować interfejs `SortingAlgorithm`
w pakiecie `logic` i być zarejestrowane jako beany Spring (np. przez
`@Component`). Metoda `getName()` określa unikalną nazwę używaną w żądaniu,
a `sort(data, comparator)` sortuje otrzymaną listę w miejscu za pomocą
przekazanego komparatora. Implementacje muszą umożliwiać równoległe
wywołania, np. przechowując stan sortowania tylko w zmiennych lokalnych.

Planowane nazwy to `bubble`, `insertion`, `selection`, `merge`, `quick`
i `heap`. Obecnie nie ma implementacji tych algorytmów; endpoint uruchamia
wyłącznie zarejestrowane implementacje. Testy korzystają z implementacji
testowych. Obsługa błędów HTTP 400 z komunikatem JSON jest zadaniem #11.

## Skład zespołu:
- Jakub Zdzierak
- Kacper Skowroński
- Jan Sikora
- Aleksander Nowicki

## Linki
- [Planowanie sprintu](https://io-labs-e2bc7d.netlify.app/08-sprint-planning/49d483076c361293e4870b3f43c03324.html#planowanie-zakresu-sprintu)
- [Zasady punktowania dla sprintu 1](https://docs.google.com/spreadsheets/d/e/2PACX-1vTn6j3M8pmGEzrsQk8mXse7lVHUdhYWkfxbkQiYI23rBtwM4N3bWw0qtupW-gesfCkcYasnZ-eEXl-F/pubhtml)
- [Nasz plan dla sprintu 1](https://docs.google.com/spreadsheets/d/1I3q4bnVQuy9JOPVRqIYRd4Ogg8Mc92mv/edit?usp=sharing&ouid=111902390768541097797&rtpof=true&sd=true)

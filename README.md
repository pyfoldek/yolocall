<p align="center"><img src="docs/icon.svg" width="120" alt="YoloCall"></p>

<h1 align="center">YoloCall</h1>

<p align="center">Звонилка со щитом от незнакомых номеров<br>и звонками без следа</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android: 10+">
  <a href="https://github.com/Chooloo/koler"><img src="https://img.shields.io/badge/%D0%BE%D1%81%D0%BD%D0%BE%D0%B2%D0%B0-Koler-6750A4?style=for-the-badge" alt="основа: Koler"></a>
  <img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-GPL--3.0-4F378B?style=for-the-badge" alt="лицензия: GPL-3.0">
</p>

<p align="center"><a href="https://yolo.pyfold.org"><b>Скачать APK</b></a></p>

<p align="center">
  <img src="docs/screens/recents.webp" width="24%" alt="Недавние">
  <img src="docs/screens/dialpad.webp" width="24%" alt="Набор">
  <img src="docs/screens/shield.webp" width="24%" alt="Щит">
  <img src="docs/screens/call.webp" width="24%" alt="Разговор">
</p>

## Приватность

- Нет разрешения на интернет. Сборка падает, если оно появится в APK
- Звонок без следа: разовый или для выбранных номеров, запись исчезает из журнала телефона
- Замок на приложении: отпечаток, лицо или пароль экрана
- Имя звонящего скрыто, пока телефон заблокирован
- История чистится сама через 1, 7, 30 или 90 дней
- Запрет скриншотов, данные не попадают в резервные копии

## Щит

- Незнакомые и скрытые номера: звонят, молчат или сбрасываются
- Повторный звонок за 3 минуты всё равно проходит
- Блокировка по началу номера, контакты дозваниваются всегда

## Удобство

- Поиск на клавиатуре по имени кириллицей и латиницей, `8` и `+7` считаются одним
- Заметка к номеру видна во время входящего
- Свайп по строке: вправо звонок, влево сообщение
- Ответ кнопками или свайпом, отказ с сообщением, тишина переворотом телефона
- Статистика разговоров в карточке

## Оформление

Material You: цвета обоев или девять своих, AMOLED, три размера строк, три скругления, четыре формы аватара, фон звонка.

## Сборка

`./gradlew :koler:assembleRelease`, нужны JDK 17 и Android SDK 37. APK собирает GitHub Actions, вкладка Actions → артефакт YoloCall.

## Лицензия

GPL v3, см. [LICENSE](LICENSE). Основано на Koler 1.7.0 © Chooloo; изменено в декабре 2026 года: интерфейс, приватность, фильтр звонков. Модуль Kontacts удалён.

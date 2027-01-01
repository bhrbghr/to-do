# ToDo CLI (Java 17+)

## ساختار پروژه

```text
.
├── src/
│   └── todo/
│       ├── Main.java
│       ├── cli/            # دریافت ورودی و نمایش خروجی
│       ├── model/          # موجودیت‌ها و مقدارها (User, TodoList, Task, Priority)
│       ├── repository/     # واسط‌های مخزن، DataAccessException و پیاده‌سازی‌های درون‌حافظه‌ای
│       └── service/        # منطق کاربردی و بررسی قوانین (Auth, List, Task, Session)
├── initial/                # نسخهٔ اولیه پیش از بازطراحی
├── test/
│   └── todo/               # آزمون‌های سرویس (Tests.java) و خط فرمان (CliTests.java)
├── docs/
│   ├── behavior/           # سناریو و خروجی‌های مقایسه دو نسخه
│   ├── diagrams/           # فایل‌های منبع و تصویر نمودارها
│   └── report.pdf          # گزارش نهایی پروژه
├── .gitignore
└── README.md
```

## اجرا

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out todo.Main
```

## ساخت و اجرای JAR

```bash
jar --create --file todo.jar --main-class todo.Main -C out .
java -jar todo.jar
```

(فقط `out` حاصل از کامپایل `src` را بسته‌بندی کنید؛ پیش از آن `out` قبلی را پاک کنید.)

## قرارداد مخزن‌ها

- در خطای دسترسی به داده، متدها `DataAccessException` می‌دهند.
- `findById` و `findByUsername`: نبودن مورد یعنی `Optional` خالی.
- `findByOwner` و `findByList`: نبودن مورد یعنی لیست خالی؛ به ترتیب شناسه.
- `save` مورد جدید را اضافه یا مورد هم‌شناسه را جایگزین می‌کند.

## ساختار و مسئولیت‌ها

| داستان | cli | service | repository |
|---|---|---|---|
| 1–3 | ورودی حساب | AuthService، Session | UserRepository |
| 4–6 | ورودی و نمایش فهرست | ListService | List, Task |
| 7–12 | ورودی، تأیید، نمایش | TaskService | Task, List |

## SOLID

- **SRP:** ورودی/خروجی، قانون‌ها و ذخیره‌سازی جدا هستند.
- **OCP و DIP:** مخزن و هش از طریق interface و سازنده تزریق می‌شوند.
- **LSP:** هر پیاده‌سازی باید قرارداد مستندشده‌ی مخزن را رعایت کند.
- **ISP:** برای هر داده یک interface کوچک در نظر گرفته شده است.

## فرض‌ها

- نام کاربری و نام فهرست به بزرگی/کوچکی حروف حساس‌اند.
- داده‌ها با بسته‌شدن برنامه پاک می‌شوند.

## Git

```bash
git switch -c develop
git switch -c feature/domain   # هر مرحله یک شاخه و یک Pull Request به develop
git commit -m "docs: add domain model"
# در پایان، نسخهٔ نهایی از develop به main ادغام می‌شود
```

## آزمون

```bash
javac -encoding UTF-8 -d out $(find src test -name '*.java')
java -cp out todo.Tests
java -cp out todo.CliTests
```

گزارش در `docs/report.pdf` و منبع نمودارها در `docs/diagrams/` است.

## Baseline

نسخه‌ی اولیه در پوشه‌ی `initial` و نسخه‌ی نهایی در پوشه‌ی `src` قرار دارد. نسخه‌ی نهایی بازطراحی نسخه‌ی اولیه مطابق معماری لایه‌ای و اصول SOLID است.

## زبان پیام‌ها

پیام‌های برنامه انگلیسی‌اند. معادل عبارت‌های صورت تمرین:

| صورت تمرین | خروجی برنامه |
|---|---|
| مورد یافت نشد | Item not found |
| بدون مهلت | No due date |

## مقایسه‌ی رفتار دو نسخه

سناریو و خروجی‌ها در `docs/behavior/` هستند. هر نسخه را جدا کامپایل کنید و همان `scenario.txt` را به آن بدهید:

```bash
java -cp out todo.Main < docs/behavior/scenario.txt
```

# Project run cheyyadam – Telugu (English letters)

## Munduga check cheyyalsinavi

- Java: `java -version`
- Java compiler: `javac -version`
- Maven: `mvn --version`
- MySQL Server service Running lo undali.

Mee laptop lo JDK 26.0.2 mariyu Maven 3.10.3 already configure ayyayi. Ee project Java 17 language target use chestundi; newer JDK tho build cheyyachu.

## IntelliJ lo open cheyyadam

1. ZIP ni Extract All cheyyandi.
2. IntelliJ IDEA open cheyyandi.
3. Open click chesi extracted `timetable-system` folder select cheyyandi. `pom.xml` unna folder ne select cheyyali.
4. Maven dependencies load ayye varaku wait cheyyandi.
5. IntelliJ Terminal open cheyyandi.

## MySQL password set cheyyadam

PowerShell terminal ayithe:

```powershell
$env:DB_PASSWORD="mee_mysql_root_password"
```

Command Prompt ayithe:

```cmd
set DB_PASSWORD=mee_mysql_root_password
```

`mee_mysql_root_password` place lo mee actual MySQL root password pettandi.

## Application run cheyyadam

Terminal lo `pom.xml` unna project folder lo ee command run cheyyandi:

```cmd
mvn clean spring-boot:run
```

Application start ayyaka Chrome lo ee address open cheyyandi:

```text
http://localhost:8080
```

## First admin login

New empty database ayithe:

- User ID: `admin`
- Password: `admin123`

Login ayyaka admin page lo departments, sections, subjects, rooms, periods, faculty, students add cheyyandi. Tarvata timetable entries create chesi Publish timetable click cheyyandi.

## API ekkada undi?

`src/main/java/com/college/tt/Api.java` file lo REST endpoints unnayi.

`src/main/java/com/college/tt/App.java` lo Spring Boot main class, Spring Security, password encoder, first admin creation unnayi.

`src/main/resources/application.properties` lo MySQL connection settings unnayi.

Detailed endpoint list kosam `API_DOCUMENTATION.md` chudandi.

## Error vaste

- `Access denied for user 'root'`: DB_PASSWORD correct ga set cheyyandi.
- `Communications link failure`: MySQL Server service start cheyyandi.
- `Port 8080 already in use`: vere application 8080 port use chestundi; aa application stop cheyyandi.
- Maven dependency download error: internet connection check chesi malli `mvn clean spring-boot:run` run cheyyandi.

package Builder;

import java.util.*;
import java.io.*;

// Стиль отчета
class ReportStyle {
    String bgColor;
    String fontColor;
    int fontSize;

    public ReportStyle(String bgColor, String fontColor, int fontSize) {
        this.bgColor = bgColor;
        this.fontColor = fontColor;
        this.fontSize = fontSize;
    }
}

// Класс отчета
class Report {
    String header;
    String content;
    String footer;
    List<String> sections = new ArrayList<>();
    ReportStyle style;
    String format;

    public void exportToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            if (format.equals("html")) {
                writer.println("<html><head>");
                writer.println("<style>");
                writer.println("body { background: " + style.bgColor + "; color: " + style.fontColor + "; font-size: " + style.fontSize + "px; }");
                writer.println("h1 { color: " + style.fontColor + "; }");
                writer.println("</style>");
                writer.println("</head><body>");
            }

            writer.println(header);
            writer.println(content);
            for (String section : sections) {
                writer.println(section);
            }
            writer.println(footer);

            if (format.equals("html")) {
                writer.println("</body></html>");
            }

            System.out.println("  Файл создан: " + filename);
        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}

// Интерфейс строителя
interface IReportBuilder {
    IReportBuilder setHeader(String header);
    IReportBuilder setContent(String content);
    IReportBuilder setFooter(String footer);
    IReportBuilder addSection(String name, String content);
    IReportBuilder setStyle(ReportStyle style);
    Report build();
}

// Строитель для текстового отчета
class TextReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public TextReportBuilder() {
        report.format = "txt";
    }

    public IReportBuilder setHeader(String header) {
        report.header = "========== " + header.toUpperCase() + " ==========\n";
        return this;
    }

    public IReportBuilder setContent(String content) {
        report.content = "\n" + content + "\n";
        return this;
    }

    public IReportBuilder setFooter(String footer) {
        report.footer = "\n--------------------------------\n" + footer + "\n";
        return this;
    }

    public IReportBuilder addSection(String name, String content) {
        report.sections.add("\n--- " + name + " ---\n" + content);
        return this;
    }

    public IReportBuilder setStyle(ReportStyle style) {
        report.style = style;
        return this;
    }

    public Report build() {
        return report;
    }
}

// Строитель для HTML отчета
class HtmlReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public HtmlReportBuilder() {
        report.format = "html";
    }

    public IReportBuilder setHeader(String header) {
        report.header = "<h1>" + header + "</h1>\n";
        return this;
    }

    public IReportBuilder setContent(String content) {
        report.content = "<p>" + content + "</p>\n";
        return this;
    }

    public IReportBuilder setFooter(String footer) {
        report.footer = "<hr><small>" + footer + "</small>\n";
        return this;
    }

    public IReportBuilder addSection(String name, String content) {
        report.sections.add("<div class='section'><h2>" + name + "</h2><p>" + content + "</p></div>\n");
        return this;
    }

    public IReportBuilder setStyle(ReportStyle style) {
        report.style = style;
        return this;
    }

    public Report build() {
        return report;
    }
}

// Директор
class ReportDirector {
    public Report createSalesReport(IReportBuilder builder) {
        return builder
                .setHeader("Отчет о продажах")
                .setContent("Продажи за месяц: 1.2 млн рублей")
                .addSection("Топ товары", "1. Ноутбуки\n2. Смартфоны\n3. Планшеты")
                .addSection("Динамика", "Рост на 15% по сравнению с прошлым месяцем")
                .setFooter("Отчет сгенерирован: " + new Date())
                .build();
    }

    public Report createEmployeeReport(IReportBuilder builder) {
        return builder
                .setHeader("Отчет по сотрудникам")
                .setContent("Всего сотрудников: 45")
                .addSection("Отделы", "IT: 15\nПродажи: 20\nHR: 5\nБухгалтерия: 5")
                .addSection("Новые сотрудники", "За месяц принято: 3 человека")
                .setFooter("Конфиденциально")
                .build();
    }
}

// Тестирование
public class BuilderTest {
    public static void main(String[] args) {
        System.out.println("=== ПАТТЕРН BUILDER ===\n");

        ReportDirector director = new ReportDirector();

        // Стили для отчетов
        ReportStyle corporateStyle = new ReportStyle("white", "navy", 14);
        ReportStyle simpleStyle = new ReportStyle("white", "black", 12);

        // 1. Текстовые отчеты
        System.out.println("Создание текстовых отчетов:");

        TextReportBuilder textBuilder = new TextReportBuilder();
        textBuilder.setStyle(simpleStyle);

        Report salesReport = director.createSalesReport(textBuilder);
        salesReport.exportToFile("sales_report.txt");

        Report employeeReport = director.createEmployeeReport(textBuilder);
        employeeReport.exportToFile("employees_report.txt");

        // 2. HTML отчеты
        System.out.println("\nСоздание HTML отчетов:");

        HtmlReportBuilder htmlBuilder = new HtmlReportBuilder();
        htmlBuilder.setStyle(corporateStyle);

        Report salesHtml = director.createSalesReport(htmlBuilder);
        salesHtml.exportToFile("sales_report.html");

        Report employeeHtml = director.createEmployeeReport(htmlBuilder);
        employeeHtml.exportToFile("employees_report.html");

        // 3. Ручное создание отчета (без Director)
        System.out.println("\nРучное создание:");

        Report customReport = new TextReportBuilder()
                .setStyle(new ReportStyle("white", "black", 11))
                .setHeader("Мой отчет")
                .setContent("Произвольное содержание")
                .addSection("Заметка", "Это важная заметка")
                .addSection("Комментарий", "Все работает отлично")
                .setFooter("Конец отчета")
                .build();

        customReport.exportToFile("custom_report.txt");

        System.out.println("\n✓ Все отчеты созданы! Проверьте папку проекта.");
    }
}

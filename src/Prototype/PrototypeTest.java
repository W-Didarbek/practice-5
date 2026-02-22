package Prototype;

import java.util.*;

// Класс оружия
class Weapon implements Cloneable {
    String name;
    int damage;

    public Weapon(String name, int damage) {
        this.name = name;
        this.damage = damage;
    }

    @Override
    public Weapon clone() {
        try {
            return (Weapon) super.clone();
        } catch (CloneNotSupportedException e) {
            return new Weapon(this.name, this.damage);
        }
    }

    @Override
    public String toString() {
        return name + " (урон: " + damage + ")";
    }
}

// Класс брони
class Armor implements Cloneable {
    String name;
    int defense;

    public Armor(String name, int defense) {
        this.name = name;
        this.defense = defense;
    }

    @Override
    public Armor clone() {
        try {
            return (Armor) super.clone();
        } catch (CloneNotSupportedException e) {
            return new Armor(this.name, this.defense);
        }
    }

    @Override
    public String toString() {
        return name + " (защита: " + defense + ")";
    }
}

// Класс способности
class Skill implements Cloneable {
    String name;
    int power;
    String type; // "магия" или "физика"

    public Skill(String name, int power, String type) {
        this.name = name;
        this.power = power;
        this.type = type;
    }

    @Override
    public Skill clone() {
        try {
            return (Skill) super.clone();
        } catch (CloneNotSupportedException e) {
            return new Skill(this.name, this.power, this.type);
        }
    }

    @Override
    public String toString() {
        return name + " (сила: " + power + ", " + type + ")";
    }
}

// Класс персонажа
class Character implements Cloneable {
    String name;
    int health;
    int strength;
    int agility;
    int intelligence;

    Weapon weapon;
    Armor armor;
    List<Skill> skills;

    public Character(String name, int health, int strength, int agility, int intelligence) {
        this.name = name;
        this.health = health;
        this.strength = strength;
        this.agility = agility;
        this.intelligence = intelligence;
        this.skills = new ArrayList<>();
    }

    public void setWeapon(Weapon weapon) {
        this.weapon = weapon;
    }

    public void setArmor(Armor armor) {
        this.armor = armor;
    }

    public void addSkill(Skill skill) {
        this.skills.add(skill);
    }

    // ГЛУБОКОЕ КЛОНИРОВАНИЕ
    @Override
    public Character clone() {
        try {
            Character cloned = (Character) super.clone();

            // Клонируем оружие
            if (this.weapon != null) {
                cloned.weapon = this.weapon.clone();
            }

            // Клонируем броню
            if (this.armor != null) {
                cloned.armor = this.armor.clone();
            }

            // Клонируем список способностей
            cloned.skills = new ArrayList<>();
            for (Skill skill : this.skills) {
                cloned.skills.add(skill.clone());
            }

            return cloned;
        } catch (CloneNotSupportedException e) {
            return null;
        }
    }

    public void showInfo() {
        System.out.println("\n ПЕРСОНАЖ: " + name);
        System.out.println("Здоровье: " + health);
        System.out.println("Сила: " + strength + ", Ловкость: " + agility + ", Интеллект: " + intelligence);
        System.out.println("Оружие: " + (weapon != null ? weapon : "нет"));
        System.out.println("Броня: " + (armor != null ? armor : "нет"));
        System.out.println("Способности:");
        if (skills.isEmpty()) {
            System.out.println("  нет способностей");
        } else {
            for (Skill skill : skills) {
                System.out.println("  • " + skill);
            }
        }
    }
}

// Тестирование
public class PrototypeTest {
    public static void main(String[] args) {
        System.out.println("ПАТТЕРН PROTOTYPE");

        // 1. СОЗДАЕМ ОРИГИНАЛЬНОГО ПЕРСОНАЖА (ШАБЛОН)
        System.out.println("\n1. Создание шаблонного персонажа:");

        Character template = new Character("Рыцарь-шаблон", 100, 15, 10, 8);

        // Добавляем снаряжение
        template.setWeapon(new Weapon("Двуручный меч", 25));
        template.setArmor(new Armor("Латная броня", 20));

        // Добавляем способности
        template.addSkill(new Skill("Удар щитом", 15, "физика"));
        template.addSkill(new Skill("Мощный удар", 30, "физика"));
        template.addSkill(new Skill("Лечение", 10, "магия"));

        template.showInfo();

        // 2. КЛОНИРУЕМ ПЕРСОНАЖЕЙ
        System.out.println("\n2. Клонирование персонажей:");

        // Клон 1 - меняем только имя
        Character knight1 = template.clone();
        knight1.name = "Сэр Ланселот";
        knight1.health = 120; // меняем здоровье

        // Клон 2 - меняем имя и улучшаем оружие
        Character knight2 = template.clone();
        knight2.name = "Сэр Гавейн";
        knight2.weapon.damage = 35; // улучшаем урон (оригинал не изменится!)

        // Клон 3 - меняем имя, броню и добавляем способность
        Character knight3 = template.clone();
        knight3.name = "Сэр Парцифаль";
        knight3.armor.defense = 25; // улучшаем защиту
        knight3.addSkill(new Skill("Огненный шар", 25, "магия")); // добавляем новую способность

        // Показываем всех клонов
        knight1.showInfo();
        knight2.showInfo();
        knight3.showInfo();

        // 3. ПРОВЕРЯЕМ ЧТО ОРИГИНАЛ НЕ ИЗМЕНИЛСЯ
        System.out.println("\n3. Проверка оригинала (не изменился):");
        template.showInfo();

        // 4. ДЕМОНСТРАЦИЯ ГЛУБОКОГО КЛОНИРОВАНИЯ
        System.out.println("\n4. Демонстрация глубокого клонирования:");
        System.out.println("Оригинал меча: " + template.weapon.damage + " урона");
        System.out.println("Меч клона knight2: " + knight2.weapon.damage + " урона (улучшен)");
        System.out.println("Меч оригинала после изменения клона: " + template.weapon.damage + " урона (не изменился)");

        // 5. СОЗДАЕМ НОВОГО ПЕРСОНАЖА НА ОСНОВЕ КЛОНА
        System.out.println("\n5. Создание персонажа на основе клона:");

        Character knight4 = knight2.clone();
        knight4.name = "Сэр Тристан";
        knight4.agility = 15; // повышаем ловкость
        knight4.addSkill(new Skill("Невидимость", 5, "магия"));

        knight4.showInfo();
    }
}

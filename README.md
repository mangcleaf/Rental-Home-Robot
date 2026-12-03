# Rental-Home-Robot

CSE 3241 Database Systems Project

This repository contains a Java application for managing a robot rental system, using SQLite and JDBC for database operations.

## Setup and Running the Application

For instructions on importing the project into Visual Studio Code, installing dependencies, compiling the application, and running the program, see the [Application README](application/README.md).

## Table of Contents
.vscode
    launch.json
    settings.json
application (the Java program)
    lib
        sqlite-jdbc-3.32.3.2.jar
    src
        main
            DataAccess
                DatabaseConnection.java
            Entity
                Customer.java
                Equipment.java
                Robot.java
            EntityManager
                CustomerManager.java
                RentalManager.java
                RobotManager.java
            MenuOptions
                CustomerMenu.java
                RentalMenu.java
                ReportsMenu.java
                RobotMenu.java
            App.java
            MainMenu.java
    README.md
database (SQL to create database, csv files, SQL queries, etc)
    csv
        Advertisement.csv
        Customer.csv
        CustomerFacilityDistance.csv
        CustomerViewsAdvertisement.csv
        DeliveryPickup.csv
        Equipment.csv
        EquipmentModel.csv
        Facility.csv
        FacilityOrders.csv
        Maintenance.csv
        Manager.csv
        OrderItems.csv
        Readiness.csv
        README.md
        Rentals.csv
        Reviews.csv
        Robot.csv
        Staff.csv
        Supervisor.csv
        SupportTicket.csv
    txt
        AdvancedQueries.txt
        Create.txt
        ExtraQueries.txt
        FixedQueries.txt
        Populate.txt
        Prompts.txt
        Queries.txt
        Views.txt
        README.md
    README.md
    Rental-Home-Robot-CH4.db
.gitignore
README.md



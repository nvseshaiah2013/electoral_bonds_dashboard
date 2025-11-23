# Electoral Bonds Dashboard

A comprehensive dashboard to visualize and analyze Electoral Bonds data. This application parses electoral bond data and presents it through an interactive and aesthetically pleasing user interface.

## 🚀 Features

*   **Data Visualization**: Interactive Pie Charts showing:
    *   Top 10 Political Parties (Redeemers)
    *   Top 10 Companies (Buyers)
*   **Detailed Insights**:
    *   Total Amount Purchased and Redeemed.
    *   Top Donor and Top Receiver highlights.
*   **Searchable Tables**:
    *   Filter Political Parties and Companies by name.
    *   View total amounts and transaction counts.
*   **Interactive Details**:
    *   Click on any Company or Party name to view detailed bond transactions (Bond No, Amount, Dates, Counterparty).
*   **Modern UI**:
    *   "Executive Gold" dark theme for a premium financial look.
    *   Responsive design for various screen sizes.
    *   Diverse color palette for clear data distinction.

## 🛠️ Tech Stack

*   **Backend**: Java 17, Spring Boot 3.2.4
*   **Database**: H2 In-Memory Database
*   **PDF Parsing**: Apache PDFBox
*   **Frontend**: HTML5, CSS3, Vanilla JavaScript
*   **Charting Library**: Chart.js

## 📸 Screenshots

*(Add your screenshots here)*

### Dashboard Overview
![Dashboard Overview](screenshots/dashboard_overview.png)

### Detailed View (Modal)
![Detailed View](screenshots/detail_view.png)

## ⚙️ Prerequisites

*   Java 17 or higher
*   Maven 3.6+

## 🏃‍♂️ How to Run

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/nvseshaiah2013/electoral_bonds_dashboard.git
    cd electoral_bonds_dashboard
    ```

2.  **Build and Run the Application**:
    ```bash
    mvn clean compile -DskipTests spring-boot:run
    ```

3.  **Access the Dashboard**:
    Open your browser and navigate to:
    [http://localhost:8080/index.html](http://localhost:8080/index.html)

## 🔌 API Endpoints

The application exposes the following REST endpoints:

*   `GET /read-buyers`: List of all bond buyers.
*   `GET /read-redeemers`: List of all bond redeemers.
*   `GET /companies`: List of all unique companies.
*   `GET /parties`: List of all unique political parties.
*   `GET /companies-summary/?companyName={name}`: Detailed summary for a specific company.
*   `GET /parties-summary/?partyName={name}`: Detailed summary for a specific party.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

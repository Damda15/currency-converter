# Currency Converter 💱

Proyecto en **Java** desarrollado como práctica del curso de programación orientada a objetos.  
Permite convertir valores entre distintas monedas utilizando tasas de cambio actualizadas.

## 🚀 Características
- Conversión entre diferentes monedas (ejemplo: USD, EUR, ARS, BRL, etc.).
- Uso de APIs externas para obtener tasas de cambio en tiempo real.
- Menú interactivo en consola.
- Código organizado siguiendo principios de **POO** (herencia, encapsulamiento, polimorfismo).

## 🛠️ Tecnologías utilizadas
- Java JDK 21
- IntelliJ IDEA
- Biblioteca para manejo de JSON (`Gson` o similar)
- API de tipo de cambio (ej: ExchangeRate API)

## 📂 Estructura del proyecto
src/
├── Main.java
├── model/
│ ├── Currency.java
│ ├── ExchangeRate.java
├── service/
│ ├── CurrencyConverter.java
│ └── ApiService.java
└── util/
└── InputHelper.java


## 📦 Instalación y uso
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/TU-USUARIO/currency-converter.git

package com.example.data

import com.example.model.DecisionCategory

object CatalogCategories {
    val all: List<DecisionCategory> = listOf(
        DecisionCategory(
            id = "products",
            titleEn = "Product Comparison",
            titleHi = "उत्पाद तुलना",
            titleMr = "उत्पादन तुलना",
            subtopics = listOf(
                "AC vs Cooler",
                "Refrigerator Comparison",
                "Washing Machine Comparison",
                "Inverter vs Non-Inverter AC",
                "Brand vs Brand",
                "Price & Warranty Comparison",
                "Total Ownership Cost",
                "Best Products Within Budget"
            ),
            defaultCalculatorId = "tco",
            samplePrompt = "I need a cooling option for a 150 sq ft room in Pune with a budget of ₹32,000. Should I buy a 1.5T Inverter AC or a desert cooler?"
        ),
        DecisionCategory(
            id = "money",
            titleEn = "Money & Saving",
            titleHi = "पैसा और बचत",
            titleMr = "पैसा आणि बचत",
            subtopics = listOf(
                "Monthly Budget Planner",
                "Daily Expense Tracker",
                "Simple & Compound Interest",
                "EMI Calculator",
                "Saving Goal Calculator",
                "Inflation Calculator",
                "Rent vs Buy Calculator",
                "Cash vs EMI Comparison"
            ),
            defaultCalculatorId = "emi",
            samplePrompt = "I want to buy a ₹60,000 appliance. Should I pay cash or take a 12-month EMI at 14% interest if my savings earn 7%?"
        ),
        DecisionCategory(
            id = "vehicles",
            titleEn = "Vehicle Comparison",
            titleHi = "वाहन तुलना",
            titleMr = "वाहन तुलना",
            subtopics = listOf(
                "EV vs Petrol vs Diesel",
                "Electric Bike vs Petrol Bike",
                "Car vs Bike",
                "Fuel Cost Calculator",
                "Charging Cost Calculator",
                "Mileage & Maintenance",
                "5-Year Ownership Cost"
            ),
            defaultCalculatorId = "ev",
            samplePrompt = "I drive 40 km daily in the city. Compare an electric scooter vs a 125cc petrol scooter over 5 years in INR."
        ),
        DecisionCategory(
            id = "solar",
            titleEn = "Solar & Energy",
            titleHi = "सोलर और ऊर्जा",
            titleMr = "सोलर आणि ऊर्जा",
            subtopics = listOf(
                "Solar kW Calculator",
                "Electricity Bill Calculator",
                "Solar vs Grid Electricity",
                "On-Grid vs Off-Grid",
                "Installation Cost",
                "Solar Payback Calculator",
                "Monthly Unit Analysis"
            ),
            defaultCalculatorId = "solar",
            samplePrompt = "My monthly electricity bill is ₹4,200. Should I install a 3 kW on-grid solar system or off-grid? Estimate payback."
        ),
        DecisionCategory(
            id = "home",
            titleEn = "Home & Property",
            titleHi = "घर और प्रॉपर्टी",
            titleMr = "घर आणि मालमत्ता",
            subtopics = listOf(
                "Rent vs Buy",
                "Flat vs Independent House",
                "Home Loan Calculator",
                "Construction Cost Estimator"
            ),
            defaultCalculatorId = "emi",
            samplePrompt = "Should I rent a 2BHK for ₹22,000/month or buy a ₹65 lakh flat with a 20-year home loan at 8.7%?"
        ),
        DecisionCategory(
            id = "technology",
            titleEn = "Technology",
            titleHi = "टेक्नोलॉजी",
            titleMr = "तंत्रज्ञान",
            subtopics = listOf(
                "Android vs iPhone",
                "Laptop vs Desktop",
                "Tablet vs Laptop",
                "Processor Comparison",
                "Gaming Performance",
                "Price vs Performance"
            ),
            defaultCalculatorId = "tco",
            samplePrompt = "I have a budget of ₹40,000 and need a laptop for gaming and studying. Help me decide what matters most."
        ),
        DecisionCategory(
            id = "lifestyle",
            titleEn = "Lifestyle & Travel",
            titleHi = "लाइफस्टाइल और यात्रा",
            titleMr = "जीवनशैली आणि प्रवास",
            subtopics = listOf(
                "Train vs Flight",
                "Online vs Offline Shopping",
                "Hotel vs Homestay",
                "Trip Budget Calculator"
            ),
            defaultCalculatorId = "budget",
            samplePrompt = "Compare travelling from Mumbai to Delhi by 2AC train vs economy flight including time value and local transfers."
        ),
        DecisionCategory(
            id = "education",
            titleEn = "Education",
            titleHi = "शिक्षा",
            titleMr = "शिक्षण",
            subtopics = listOf(
                "College Comparison",
                "Course Comparison",
                "Online vs Offline Education",
                "Course Fees Comparison"
            ),
            defaultCalculatorId = "savings",
            samplePrompt = "Should I pursue an online data analytics certification (₹45,000) or an offline weekend bootcamp (₹1,20,000)?"
        ),
        DecisionCategory(
            id = "business",
            titleEn = "Business & Career",
            titleHi = "बिज़नेस और करियर",
            titleMr = "व्यवसाय आणि करिअर",
            subtopics = listOf(
                "Job vs Business",
                "Startup Cost Calculator",
                "Profit Margin Calculator",
                "Business Expense Planner",
                "Career Comparison"
            ),
            defaultCalculatorId = "compound",
            samplePrompt = "I earn ₹9 LPA in a stable job and want to start a cloud kitchen with ₹4 lakh savings. How should I evaluate the risk?"
        )
    )

    fun byId(id: String): DecisionCategory =
        all.firstOrNull { it.id == id } ?: all.first()
}

package com.astopper.app

data class Q(val subject: String, val q: String, val options: List<String>, val answer: Int)

object Bank {
    val subjects = listOf("Maths", "Science", "Social Science")

    fun forSubject(s: String) = all.filter { it.subject == s }

    val all = listOf(
        // ---------- Maths ----------
        Q("Maths", "HCF of 12 and 18 is?", listOf("3", "6", "9", "36"), 1),
        Q("Maths", "Discriminant of x² − 4x + 4 = 0 is?", listOf("0", "4", "8", "16"), 0),
        Q("Maths", "Sum of first 10 natural numbers is?", listOf("45", "50", "55", "60"), 2),
        Q("Maths", "Value of sin 30° is?", listOf("1", "1/2", "√3/2", "0"), 1),
        Q("Maths", "Distance of point (3, 4) from the origin is?", listOf("3", "4", "5", "7"), 2),
        Q("Maths", "A quadratic polynomial has at most how many zeroes?", listOf("1", "2", "3", "4"), 1),
        Q("Maths", "If tan θ = 1, then θ is?", listOf("30°", "45°", "60°", "90°"), 1),
        Q("Maths", "Probability of a sure event is?", listOf("0", "0.5", "1", "2"), 2),
        Q("Maths", "nth term of an AP is?", listOf("a + nd", "a + (n − 1)d", "a − (n − 1)d", "an + d"), 1),
        Q("Maths", "Curved surface area of a cylinder is?", listOf("πr²h", "2πrh", "2πr(r + h)", "πrl"), 1),

        // ---------- Science ----------
        Q("Science", "Chemical formula of baking soda is?", listOf("Na₂CO₃", "NaHCO₃", "NaOH", "NaCl"), 1),
        Q("Science", "SI unit of electric current is?", listOf("Volt", "Ohm", "Ampere", "Watt"), 2),
        Q("Science", "Focal length of a plane mirror is?", listOf("Zero", "Infinity", "1 m", "Negative"), 1),
        Q("Science", "pH of a neutral solution is?", listOf("0", "5", "7", "14"), 2),
        Q("Science", "Which gas is released when zinc reacts with dilute HCl?", listOf("Oxygen", "Hydrogen", "Chlorine", "CO₂"), 1),
        Q("Science", "Ohm's law is?", listOf("V = IR", "V = I/R", "I = VR", "R = VI"), 0),
        Q("Science", "Which hormone controls blood sugar level?", listOf("Auxin", "Thyroxin", "Insulin", "Adrenaline"), 2),
        Q("Science", "Plant hormone that promotes cell elongation is?", listOf("Auxin", "Cytokinin", "Abscisic acid", "Ethylene"), 0),
        Q("Science", "Functional unit of the kidney is?", listOf("Neuron", "Nephron", "Alveoli", "Villi"), 1),
        Q("Science", "Lens formula is?", listOf("1/v + 1/u = 1/f", "1/v − 1/u = 1/f", "v − u = f", "1/f = u − v"), 1),

        // ---------- Social Science ----------
        Q("Social Science", "Champaran Satyagraha (1917) was led by?", listOf("Nehru", "Gandhiji", "Patel", "Bose"), 1),
        Q("Social Science", "Jallianwala Bagh massacre took place in the year?", listOf("1905", "1919", "1930", "1942"), 1),
        Q("Social Science", "Architect of German unification was?", listOf("Garibaldi", "Mazzini", "Otto von Bismarck", "Napoleon"), 2),
        Q("Social Science", "Black soil is best suited for which crop?", listOf("Cotton", "Rice", "Tea", "Jute"), 0),
        Q("Social Science", "Bhakra Nangal multipurpose project is built on which river?", listOf("Ganga", "Sutlej", "Narmada", "Godavari"), 1),
        Q("Social Science", "'Government of the people, by the people, for the people' was said by?", listOf("Gandhi", "Lincoln", "Ambedkar", "Churchill"), 1),
        Q("Social Science", "Non-Cooperation Movement began in the year?", listOf("1915", "1920", "1930", "1942"), 1),
        Q("Social Science", "Who issues currency notes in India (except ₹1 note)?", listOf("SBI", "Finance Ministry", "RBI", "NABARD"), 2),
        Q("Social Science", "Soil formed by deposits of rivers is called?", listOf("Alluvial", "Black", "Laterite", "Desert"), 0),
        Q("Social Science", "Rowlatt Act was passed in the year?", listOf("1909", "1919", "1927", "1935"), 1)
    )
}

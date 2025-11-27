package excel.viewmodel;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.concurrent.ConcurrentLinkedDeque;

import static javafx.beans.binding.Bindings.*;

public class Exos {
    public static void main(String[] args) {
    /* ----------------------------------------------------------------------------------
                             🧠 Exercice 1 : Nom valide
    ----------------------------------------------------------------------------------- */
        // Objectif : Vérifie si un nom est valide (non vide et sans chiffres).
        //	•	Crée une StringProperty name.
        //	•	Crée un BooleanBinding isValidName avec createBooleanBinding.
        //	•	Affiche dynamiquement dans la console :
        //    "Nom invalide" si name est vide ou contient un chiffre.

//        StringProperty name = new SimpleStringProperty();
//
//        BooleanBinding isValidName = createBooleanBinding(
//                () -> !name.get().isEmpty() && !name.get().matches(".*\\d.*"), name
//        );
//
//        name.addListener((o, ov, nv) -> {
//            if (isValidName.get()) System.out.println("Nom valide");
//            else System.out.println("Nom invalide");
//        });
//
//        // tests
//        name.set("");
//        name.set("Jean1");
//        name.set("Jean");



    /* ----------------------------------------------------------------------------------
                             🧠 Exercice 2 : Compteur dynamique
    ----------------------------------------------------------------------------------- */
        // Objectif : Affiche si le compteur est pair ou impair en temps réel.
        //
        //	•	Crée un IntegerProperty counter.
        //	•	Crée un StringBinding qui vaut "Pair" ou "Impair" selon la valeur.
        //	•	À chaque changement de counter, affiche automatiquement "Compteur = x → Pair/Impair".

//        IntegerProperty counter = new SimpleIntegerProperty(0);
//
//        StringBinding res = createStringBinding(
//                () -> {
//                    if (counter.get() % 2 == 0) return "Pair";
//                    else return "Impair";
//                }, counter
//        );
//
//        counter.addListener((o, ov, nv) -> {
//            System.out.println(res.get());
//        });
//
//        // tests
//        counter.set(1);
//        counter.set(2);
//        counter.set(3);



    /* ----------------------------------------------------------------------------------
                             🧠 Exercice 3 : Activer un bouton fictif
    ----------------------------------------------------------------------------------- */
        // Objectif : Simule l’activation d’un bouton si tous les champs sont remplis.
        //
        //	•	Trois StringProperty : username, email, password.
        //	•	Un BooleanBinding isFormValid : vrai si aucun champ n’est vide.
        //	•	Quand isFormValid passe à true, affiche "Formulaire activé".

//        StringProperty userName = new SimpleStringProperty("");
//        StringProperty email = new SimpleStringProperty("");
//        StringProperty password = new SimpleStringProperty("");
//
//        BooleanBinding re = createBooleanBinding(
//                () -> !userName.get().isEmpty() && !email.get().isEmpty() && !password.get().isEmpty(), userName, email, password
//        );
//
//        re.addListener((o, ov, nv) -> {
//            if (re.get()) System.out.println("Formulaire activé");
//        });
//
//        userName.set("charlie");
//        email.set("email");
//        System.out.println("Maintent :");
//        password.set("11");





    /* ----------------------------------------------------------------------------------
                             🧠 Exercice 4 : Calcul dynamique du total
    ----------------------------------------------------------------------------------- */
        // Objectif : Affiche le total des prix en fonction des quantités.
        //
        //	•	Deux IntegerProperty : price, quantity.
        //	•	Un IntegerBinding : total = price * quantity.
        //	•	À chaque changement, affiche "Total : x €".

//        IntegerProperty price = new SimpleIntegerProperty(1);
//        IntegerProperty quantity = new SimpleIntegerProperty(1);
//
//        IntegerBinding total = createIntegerBinding(
//                () -> price.get() * quantity.get(), price, quantity
//        );
//
//        total.addListener((o, ov, nv) -> {
//            System.out.println("Total : " + total.get() + " $");
//        });
//
//        price.set(2);
//        quantity.set(3);



    /* ----------------------------------------------------------------------------------
                     🧠 Exercice 5 : Création conditionnelle d’un message
    ----------------------------------------------------------------------------------- */
        // Objectif : Affiche un message selon l’âge.
        //
        //	•	Un IntegerProperty age.
        //	•	Un StringBinding message :
        //	•	“<18” → “Mineur”
        //	•	“>=18 et <60” → “Majeur”
        //	•	“>=60” → “Senior”
        //	•	Change la valeur de age et affiche le message.

        IntegerProperty age = new SimpleIntegerProperty(0);

        StringBinding message = createStringBinding(
                () -> {
                    if (age.get() < 18) return "Mineur";
                    else if (age.get() >= 18 && age.get() < 60) return "Majeur";
                    else return "Senior";
                }, age
        );

        age.addListener(
                (observable, oldVal, newVal) -> {
                    System.out.println(message.get());
                }
        );

        age.set(1);
        age.set(17);
        age.set(20);
        age.set(80);



    }
}

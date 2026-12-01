package ticketmachine;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class TicketMachineTest {
	private static final int PRICE = 50; // Une constante

	private TicketMachine machine; // l'objet à tester

	@BeforeEach
	public void setUp() {
		machine = new TicketMachine(PRICE); // On initialise l'objet à tester
	}

	@Test
	// On vérifie que le prix affiché correspond au paramètre passé lors de
	// l'initialisation
	// S1 : le prix affiché correspond à l’initialisation.
	void priceIsCorrectlyInitialized() {
		// Paramètres : valeur attendue, valeur effective, message si erreur
		assertEquals(PRICE, machine.getPrice(), "Initialisation incorrecte du prix");
	}

	@Test
	// S2 : la balance change quand on insère de l’argent
	void insertMoneyChangesBalance() {
		// GIVEN : une machine vierge (initialisée dans @BeforeEach)
		// WHEN On insère de l'argent
		machine.insertMoney(10);
		machine.insertMoney(20);
		// THEN La balance est mise à jour, les montants sont correctement additionnés
		assertEquals(10 + 20, machine.getBalance(), "La balance n'est pas correctement mise à jour");
	}

	@Test
	// S3 : on n’imprime pas le ticket si le montant inséré est insuffisant
	void doesNotPrintTicketIfNotEnoughMoney() {
		// GIVEN : une machine vierge
		// WHEN On insère un montant insuffisant
		machine.insertMoney(PRICE - 1);
		// THEN Le ticket n'est pas imprimé
		assertFalse(machine.printTicket(), "On ne doit pas imprimer si le montant est insuffisant");
	}

	@Test
	// S4 : on imprime le ticket si le montant inséré est suffisant
	void printsTicketIfEnoughMoney() {
		// GIVEN : une machine vierge
		// WHEN On insère exactement le prix
		machine.insertMoney(PRICE);
		// THEN Le ticket est imprimé
		assertTrue(machine.printTicket(), "On doit imprimer si le montant est suffisant");
	}

	@Test
	// S5 : quand on imprime un ticket la balance est décrémentée du prix du ticket
	void balanceIsDecrementedAfterPrintingTicket() {
		// GIVEN : une machine avec plus d'argent que le prix
		machine.insertMoney(PRICE + 20);
		// WHEN On imprime un ticket
		machine.printTicket();
		// THEN La balance est décrémentée du prix du ticket
		assertEquals(20, machine.getBalance(), "La balance n'est pas décrémentée du prix du ticket");
	}

	@Test
	// S6 : le montant collecté est mis à jour quand on imprime un ticket (pas avant)
	void totalIsUpdatedOnlyWhenTicketIsPrinted() {
		// GIVEN : une machine avec assez d'argent
		machine.insertMoney(PRICE);
		// THEN Avant l'impression, rien n'est collecté
		assertEquals(0, machine.getTotal(), "Le total ne doit pas changer avant l'impression");
		// WHEN On imprime un ticket
		machine.printTicket();
		// THEN Après l'impression, le prix est collecté
		assertEquals(PRICE, machine.getTotal(), "Le total n'est pas mis à jour après l'impression");
	}

	@Test
	// Complément S6 : un ticket refusé ne change pas le total
	void totalIsNotUpdatedIfTicketIsNotPrinted() {
		// GIVEN : une machine avec un montant insuffisant
		machine.insertMoney(PRICE - 1);
		// WHEN On tente d'imprimer
		machine.printTicket();
		// THEN Rien n'est collecté
		assertEquals(0, machine.getTotal(), "Le total ne doit pas changer si le ticket n'est pas imprimé");
	}

	@Test
	// S7 : refund() rend correctement la monnaie
	void refundReturnsCorrectAmount() {
		// GIVEN : une machine avec 80 centimes, dont 50 utilisés pour un ticket
		machine.insertMoney(80);
		machine.printTicket();
		// WHEN On demande le remboursement
		int refunded = machine.refund();
		// THEN On récupère les 30 centimes restants
		assertEquals(80 - PRICE, refunded, "La monnaie rendue est incorrecte");
	}

	@Test
	// S8 : refund() remet la balance à zéro
	void refundResetsBalanceToZero() {
		// GIVEN : une machine avec de l'argent inséré
		machine.insertMoney(80);
		// WHEN On demande le remboursement
		machine.refund();
		// THEN La balance est à zéro
		assertEquals(0, machine.getBalance(), "La balance doit être remise à zéro après refund()");
	}

	@Test
	// S9 : on ne peut pas insérer un montant négatif
	void cannotInsertNegativeAmount() {
		// WHEN On insère un montant négatif, THEN une exception est levée
		assertThrows(IllegalArgumentException.class, () -> machine.insertMoney(-10),
				"Un montant négatif doit être refusé");
	}

	@Test
	// S10 : on ne peut pas créer de machine qui délivre des tickets dont le prix est négatif
	void cannotCreateMachineWithNegativePrice() {
		// WHEN On crée une machine avec un prix négatif, THEN une exception est levée
		assertThrows(IllegalArgumentException.class, () -> new TicketMachine(-1),
				"Un prix négatif doit être refusé");
	}
}
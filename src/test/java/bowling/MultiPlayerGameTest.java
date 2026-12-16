package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MultiPlayerGameTest {

	private PartieMultiJoueurs partieMulti;

	@BeforeEach
	public void setUp() {
		partieMulti = new PartieMultiJoueurs();
	}

	@Test
	void testScenarioExempleEnonce() {
		String[] joueurs = {"Pierre", "Paul"};
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 1", partieMulti.demarreNouvellePartie(joueurs));

		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 2", partieMulti.enregistreLancer(5));
		assertEquals("Prochain tir : joueur Paul, tour n° 1, boule n° 1", partieMulti.enregistreLancer(3));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 1", partieMulti.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 2", partieMulti.enregistreLancer(7));
		assertEquals("Prochain tir : joueur Paul, tour n° 2, boule n° 1", partieMulti.enregistreLancer(3));

		assertEquals(18, partieMulti.scorePour("Pierre"));
		assertEquals(10, partieMulti.scorePour("Paul"));
	}

	@Test
	void testPartieCompleteDeuxJoueurs() {
		String[] joueurs = {"Alice", "Bob"};
		partieMulti.demarreNouvellePartie(joueurs);

		// 9 premiers tours : Alice fait des strikes (9 lancers), Bob fait des rigoles (18 lancers)
		for (int tour = 1; tour <= 9; tour++) {
			partieMulti.enregistreLancer(10); // Strike Alice
			partieMulti.enregistreLancer(0);  // Boule 1 Bob
			partieMulti.enregistreLancer(0);  // Boule 2 Bob
		}

		// 10e tour : Alice fait 3 strikes, Bob fait 2 rigoles
		partieMulti.enregistreLancer(10);
		partieMulti.enregistreLancer(10);
		partieMulti.enregistreLancer(10);
		partieMulti.enregistreLancer(0);
		String messageFin = partieMulti.enregistreLancer(0);

		assertEquals("Partie terminée", messageFin);
		assertEquals(300, partieMulti.scorePour("Alice"));
		assertEquals(0, partieMulti.scorePour("Bob"));
	}

	@Test
	void testDemarrerPartieInvalideDeclencheException() {
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.demarreNouvellePartie(null);
		});
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.demarreNouvellePartie(new String[]{});
		});
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.demarreNouvellePartie(new String[]{"Pierre", null});
		});
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.demarreNouvellePartie(new String[]{"Pierre", "   "});
		});
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.demarreNouvellePartie(new String[]{"Pierre", "Pierre"});
		});
	}

	@Test
	void testScoreJoueurInexistantOuNullDeclencheException() {
		partieMulti.demarreNouvellePartie(new String[]{"Pierre", "Paul"});
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.scorePour("Jacques");
		});
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.scorePour(null);
		});
	}

	@Test
	void testLancerSansPartieDemarreeOuApresFinDeclencheException() {
		// Avant démarrage
		assertThrows(IllegalStateException.class, () -> {
			partieMulti.enregistreLancer(5);
		});

		// Après la fin d'une partie
		partieMulti.demarreNouvellePartie(new String[]{"Solo"});
		for (int i = 0; i < 19; i++) {
			partieMulti.enregistreLancer(0);
		}
		assertEquals("Partie terminée", partieMulti.enregistreLancer(0));

		assertThrows(IllegalStateException.class, () -> {
			partieMulti.enregistreLancer(0);
		});
	}
}
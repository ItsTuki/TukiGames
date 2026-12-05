package cl.itstuki.tukigames.game.games;

import java.util.List;

/** Listas de palabras y temas en español. */
public final class WordLists {
	/** Para "Adivina la Palabra": cosas que se pueden construir en 90 segundos. */
	public static final List<String> BUILD_WORDS = List.of(
		"casa", "árbol", "barco", "castillo", "puente", "cohete", "pirámide", "faro", "molino", "iglesia",
		"avión", "auto", "tren", "guitarra", "piano", "televisor", "computador", "teléfono", "reloj", "lámpara",
		"silla", "mesa", "cama", "sofá", "paraguas", "sombrero", "zapato", "corona", "espada", "escudo",
		"arco", "bandera", "pez", "ballena", "tiburón", "pulpo", "perro", "gato", "vaca", "cerdo",
		"oveja", "caballo", "pato", "araña", "serpiente", "dragón", "dinosaurio", "mariposa", "abeja", "flor",
		"cactus", "hongo", "manzana", "plátano", "sandía", "pizza", "hamburguesa", "helado", "torta", "pan",
		"huevo", "queso", "sol", "luna", "estrella", "nube", "arcoíris", "volcán", "montaña", "isla",
		"playa", "cascada", "fogata", "robot", "fantasma", "esqueleto", "calabaza", "muñeco de nieve", "regalo", "portal",
		"cofre", "diamante", "espantapájaros", "columpio", "tobogán", "semáforo", "buzón", "pozo", "iglú", "submarino",
		"globo", "volantín", "bicicleta", "trofeo", "ancla", "llave", "campana", "vela", "libro", "lápiz",
		"tijeras", "martillo", "escalera", "ventana", "chimenea", "empanada", "completo", "tetera", "anteojos", "cerebro",
		"corazón", "ojo", "mano", "zanahoria", "tenedor", "cuchara", "taza", "botella", "mochila", "cámara",
		"sopaipilla", "trompo", "cueca", "copihue", "huemul", "cóndor", "micro", "palta", "humita", "pudú", "mote con huesillo", "ramada", "chicha", "quiltro");

	/** Para el Build Battle: temas más amplios (5 minutos). */
	public static final List<String> BUILD_THEMES = List.of(
		"Casa del futuro", "Castillo embrujado", "Barco pirata", "Comida gigante", "Mascota soñada", "Estación espacial",
		"Isla tropical", "Monstruo", "Vehículo loco", "Árbol mágico", "Templo perdido", "Parque de diversiones",
		"Fiesta de cumpleaños", "Volcán en erupción", "Ciudad submarina", "Dragón", "Robot gigante", "Tienda de dulces",
		"Granja", "Navidad", "Halloween", "Ramada dieciochera", "Valparaíso", "Completo gigante", "Isla de Pascua", "Fonda chilena", "Micro amarilla", "Faro en la tormenta", "Escuela", "Videojuego retro", "Superhéroe",
		"Instrumento musical", "Fondo del mar", "Campamento", "Montaña rusa", "Nave alienígena", "Restaurante",
		"Tren", "Cohete", "Selva", "Pirámide", "Medieval", "Desierto", "Invierno", "Fiestas Patrias", "Zoológico");

	private WordLists() {
	}
}

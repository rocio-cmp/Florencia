package com.florencia.modelo;

/**
 * Paleta de colores con la que se dibuja cada producto cuando no tiene foto.
 * Los colores se guardan como enteros RGB (0xRRGGBB) para que el modelo no dependa de AWT.
 */
public enum Paleta {
    ROSA("Rosa", new int[]{0xF2A7BC, 0xE98AA7, 0xF7C6D3, 0xFAD9E2}, 0xF6C9D3, 0xE8547E, 0xF6E3E6),
    BLANCO("Blanco", new int[]{0xFFFDF8, 0xF3ECDD, 0xFAF5EA, 0xE9E2CF}, 0xF3F3F2, 0xCFCFCF, 0xEDECEB),
    PEONIA("Peonía", new int[]{0xF4B6C8, 0xEE97B4, 0xF9D3DF, 0xE57FA0}, 0xF8D3DD, 0xE8547E, 0xF6E0E5),
    MIXTO("Mixto", new int[]{0xF7C8B5, 0xF2A7BC, 0xFFFFFF, 0xE98AA7, 0xFAD9C8}, 0xF9DDD2, 0xE8547E, 0xF8E5E0),
    ROJO("Rojo", new int[]{0xC9304F, 0xDB4863, 0xA81F3E, 0xE86A80}, 0xF3C9D0, 0x8E1630, 0xF5E0E3),
    TULIPAN("Tulipán", new int[]{0xF28CB1, 0xF7A8C4, 0xE8689A, 0xFBC3D6}, 0xF8D6DF, 0xE8547E, 0xF6E4E8);

    private final String etiqueta;
    private final int[] flores;
    private final int papel;
    private final int cinta;
    private final int fondo;

    Paleta(String etiqueta, int[] flores, int papel, int cinta, int fondo) {
        this.etiqueta = etiqueta;
        this.flores = flores;
        this.papel = papel;
        this.cinta = cinta;
        this.fondo = fondo;
    }

    public int[] getFlores() { return flores; }
    public int getPapel() { return papel; }
    public int getCinta() { return cinta; }
    public int getFondo() { return fondo; }

    @Override
    public String toString() {
        return etiqueta;
    }
}

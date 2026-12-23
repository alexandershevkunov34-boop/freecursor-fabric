package dev.freecursor;

/** Настройки: поменяйте числа и пересоберите мод. */
public final class Config {
    public static final double CURSOR_SPEED = 1.0;     // скорость курсора
    public static final double EDGE_ZONE = 0.07;       // ширина зоны поворота (доля экрана)
    public static final double EDGE_YAW_SPEED = 160;   // градусов в секунду по горизонтали
    public static final double EDGE_PITCH_SPEED = 100; // градусов в секунду по вертикали
    public static final float HAND_AIM = 0.75f;        // насколько рука доворачивается за курсором
    public static final float HAND_SHIFT_X = 0.30f;    // смещение руки по горизонтали
    public static final float HAND_SHIFT_Y = 0.12f;    // смещение руки по вертикали
    public static final float HAND_SMOOTH = 14f;       // больше = рука быстрее догоняет курсор

    public static final float GUN_RAISE = 0.15f;      // насколько поднять оружие Point Blank к взгляду
    public static final float GUN_AIM = 1.0f;         // доворот оружия за курсором

    public static final double RECOIL_GUN = 0.4;    // сила отдачи модели оружия (1.0 = как в Point Blank)
    public static final double RECOIL_CAMERA = 0.5; // сила подброса камеры

    private Config() {}
}

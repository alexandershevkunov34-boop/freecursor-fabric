package dev.freecursor;

/** Настройки: поменяйте числа и пересоберите мод. */
public final class Config {
    public static final double CURSOR_SPEED = 1.0;     // скорость курсора
    // свободная зона в центре: расстояние от середины экрана в долях (0.5 = самый край)
    public static final double DEAD_X = 0.11;          // дальше по горизонтали камера поворачивается
    public static final double DEAD_Y = 0.14;          // то же по вертикали
    public static final double EDGE_YAW_SPEED = 205;   // градусов в секунду у самого края
    public static final double EDGE_PITCH_SPEED = 135;
    public static final double EDGE_CURVE = 1.25;      // 1.0 = линейно, больше = мягче у границы зоны
    // поворот на колесике, как стиком геймпада
    public static final double STICK_RADIUS = 0.11;    // ход мыши до полного отклонения (доля ширины)
    public static final double STICK_YAW_SPEED = 190;
    public static final double STICK_PITCH_SPEED = 120;
    public static final double STICK_CURVE = 1.4;
    public static final double STICK_DEAD = 0.05;      // мелкая дрожь мыши не крутит камеру
    public static final double STICK_SMOOTH = 30;      // отклик на колесике: больше = жёстче
    public static final double TURN_SMOOTH = 14;       // разгон и торможение у краёв
    public static final boolean SHOW_HINT = true;      // окошко с подсказкой справа внизу
    public static final double CURSOR_FADE = 9;        // скорость исчезновения курсора в прицеле
    public static final float HAND_AIM = 0.75f;        // насколько рука доворачивается за курсором
    public static final float HAND_SHIFT_X = 0.30f;    // смещение руки по горизонтали
    public static final float HAND_SHIFT_Y = 0.12f;    // смещение руки по вертикали
    public static final float HAND_SMOOTH = 14f;       // больше = рука быстрее догоняет курсор

    public static final float GUN_RAISE = -0.05f;     // высота оружия Point Blank (меньше = ниже)
    public static final float GUN_AIM = 1.0f;         // доворот оружия за курсором

    public static final double RECOIL_GUN = 0.4;    // сила отдачи модели оружия (1.0 = как в Point Blank)
    public static final double RECOIL_CAMERA = 0.5; // сила подброса камеры

    public static final boolean SHOW_BODY = true;     // видеть своё тело и ноги от 1-го лица
    public static final float BODY_BACK = 0.32f;      // отодвинуть тело назад, чтобы не лезло в камеру
    public static final boolean STEP_BOB = true;      // своё покачивание камеры при ходьбе
    public static final float STEP_STRENGTH = 1.0f;   // сила покачивания

    public static final double ADS_SPEED = 0.45;     // скорость курсора и камеры в прицеле (1.0 = как от бедра)

    public static final int SCOPE_REFRESH = 3;       // оптика обновляется раз в столько кадров: больше = выше FPS

    private Config() {}
}

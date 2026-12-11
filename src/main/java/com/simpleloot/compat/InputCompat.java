package com.simpleloot.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
//? if >=26.3 {
/*import org.lwjgl.sdl.SDLMouse;*/
//?} else {
import org.lwjgl.glfw.GLFW;
//?}

public final class InputCompat {
    private InputCompat() {}

    public static boolean mouseDown(Window window, int button) {
        //? if >=26.3 {
        /*return (SDLMouse.nSDL_GetMouseState(0L, 0L) & (1 << (button - 1))) != 0;*/
        //?} else {
        return GLFW.glfwGetMouseButton(window.handle(), button) == GLFW.GLFW_PRESS;
        //?}
    }

    public static boolean keyboardDown(Window window, int code) {
        //? if >=26.3 {
        /*return InputConstants.isKeyDown(code);*/
        //?} else {
        return GLFW.glfwGetKey(window.handle(), code) == GLFW.GLFW_PRESS;
        //?}
    }

    public static boolean keyDown(Window window, InputConstants.Key key) {
        if (key.getType() == InputConstants.Type.MOUSE) {
            return mouseDown(window, key.getValue());
        }
        //? if >=26.3 {
        /*return keyboardDown(window, key.getValue());*/
        //?} else {
        return key.getType() == InputConstants.Type.KEYSYM
                && keyboardDown(window, key.getValue());
        //?}
    }
}

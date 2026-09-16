package b100.lib.client.gui.util;

import org.lwjgl.sdl.SDLKeycode;

public enum FocusDirection {
	
	NEXT_ELEMENT(true, true, false, false),
	PREV_ELEMENT(false, true, false, false),
	UP(false, false, false, true),
	DOWN(true, false, false, true),
	LEFT(false, false, false, true),
	RIGHT(true, false, false, true),
	HOME(false, false, true, false),
	END(true, false, true, false);
	
	private boolean forwards;
	private boolean tab;
	private boolean listNavigation;
	private boolean isArrowKey;
	
	private FocusDirection(boolean forwards, boolean tab, boolean listNavigation, boolean isArrowKey) {
		this.forwards = forwards;
		this.tab = tab;
		this.listNavigation = listNavigation;
		this.isArrowKey = isArrowKey;
	}
	
	public boolean isForwards() {
		return forwards;
	}
	
	public boolean isTab() {
		return tab;
	}
	
	public boolean isListNavigation() {
		return listNavigation;
	}
	
	public boolean isArrowKey() {
		return isArrowKey;
	}
	
	public static FocusDirection get(int keyCode, int modifiers) {
		boolean shift = (modifiers & SDLKeycode.SDL_KMOD_SHIFT) > 0;
		if(keyCode == SDLKeycode.SDLK_TAB) return shift ? PREV_ELEMENT : NEXT_ELEMENT;
		if(keyCode == SDLKeycode.SDLK_UP) return UP;
		if(keyCode == SDLKeycode.SDLK_DOWN) return DOWN;
		if(keyCode == SDLKeycode.SDLK_LEFT) return LEFT;
		if(keyCode == SDLKeycode.SDLK_RIGHT) return RIGHT;
		if(keyCode == SDLKeycode.SDLK_HOME) return HOME;
		if(keyCode == SDLKeycode.SDLK_END) return END;
		return null;
	}
	
}

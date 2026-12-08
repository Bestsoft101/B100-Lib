package b100.lib.client.gui.screen;

import org.lwjgl.sdl.SDLKeycode;

import b100.lib.Print;
import b100.lib.client.gui.element.Focusable;
import b100.lib.client.gui.element.GuiContainer;
import b100.lib.client.gui.element.GuiElement;
import b100.lib.client.gui.listener.ContainerListener;
import b100.lib.client.gui.listener.FocusListener;
import b100.lib.client.gui.listener.ScreenListener;
import b100.lib.client.gui.util.FocusDirection;
import b100.lib.client.gui.util.GuiUtils;
import b100.lib.client.gui.util.ListenerList;
import b100.lib.client.gui.util.ScreenWrapper;
import b100.lib.client.mixin.IScreen;
import net.minecraft.network.chat.Component;

public abstract class GuiScreen extends GuiContainer implements IScreen, FocusListener, ContainerListener {
	
	private boolean initialized = false;
	
	public double mouseX = -1;
	public double mouseY = -1;
	
	public IScreen parentScreen;
	
	/**
	 * Only one element per screen should be focused
	 */
	protected Focusable focusedElement;

	public final ListenerList<ScreenListener> screenListeners = new ListenerList<>(this);
	public final ListenerList<FocusListener> focusListeners = new ListenerList<>(this);
	
	private ScreenWrapper wrapper;
	
	public GuiScreen(IScreen parentScreen) {
		this.parentScreen = parentScreen;
		
		containerListeners.add(this);
	}
	
	public void setWrapper(ScreenWrapper wrapper) {
		this.wrapper = wrapper;
	}
	
	public final void init() {
		if(initialized) {
			return;
		}
		
		onInit();
		
		initialized = true;
	}
	
	/**
	 *      Called one time when the screen is first created.
	 * <br> Should only be used to create GUI elements, positioning is done in {@link GuiScreen#onResize()}
	 */
	protected abstract void onInit();
	
	/**
	 * Called once when the screen is created and every time the size of the game window changed, should be used to position GUI Elements
	 */
	@Override
	public void onResize() {
		super.onResize();
	}
	
	@Override
	public boolean keyEvent(int key, int scancode, int modifiers, boolean pressed, boolean repeat) {
		if(pressed && key == SDLKeycode.SDLK_ESCAPE) {
			close();
			return true;
		}
		
		if(super.keyEvent(key, scancode, modifiers, pressed, repeat)) {
			return true;
		}
		
		if(pressed && key == SDLKeycode.SDLK_BACKSPACE) {
			back();
			return true;
		}
		
		if(pressed) {
			FocusDirection focusDirection = FocusDirection.get(key, modifiers);
			if(focusDirection != null) {
				if(focusNextElement(focusDirection)) {
					return true;
				}
			}	
		}
		
		return false;
	}
	
	public void drawWrappedTooltip(Component tooltip) {
		drawWrappedTooltip(tooltip, GuiUtils.DEFAULT_TOOLTIP_WIDTH);
	}
	
	public void drawWrappedTooltip(Component tooltip, int width) {
		utils.getGraphics().setTooltipForNextFrame(utils.wrap(tooltip, width), (int) mouseX, (int) mouseY);
	}
	
	public boolean focusNextElement(FocusDirection direction) {
		Focusable next = getNextScreenFocusableElement(focusedElement, direction);
		if(next != null) {
			Print.debugPrint("Focus Element: " + next);
			next.setFocused(true);
			return true;
		}
		return false;
	}
	
	/**
	 * Search for the next focusable element on this screen, starting at the given element.
	 * <br> Screens with custom focus behavior should override this method!
	 */
	public Focusable getNextScreenFocusableElement(Focusable focusedElement, FocusDirection direction) {
		Focusable next;
		if(focusedElement != null) {
			next = Focusable.findNextFocusableElement((GuiElement) focusedElement, direction);
			
			if(next == null && direction.isTab()) {
				// Loop around
				next = getFirstFocusableElement(direction);
			}
		}else {
			next = getFirstFocusableElement(direction);
		}
		return next;
	}
	
	@Override
	public void elementAdded(GuiContainer parent, GuiElement element) {
		// Listen for focus changes on all added elements
		if(element instanceof Focusable) {
			Focusable focusable = (Focusable) element;
			focusable.getFocusListeners().add(this);
		}
		
		// Register listeners automatically
		if(element instanceof ScreenListener) {
			ScreenListener screenListener = (ScreenListener) element;
			screenListeners.add(screenListener);
		}
		if(element instanceof FocusListener) {
			FocusListener focusListener = (FocusListener) element;
			focusListeners.add(focusListener);
		}
		
		// Add a ContainerListener to all containers added to this screen
		// Make sure this method is called for all elements already added to the container
		if(element instanceof GuiContainer) {
			GuiContainer container = (GuiContainer) element;
			
			// Make sure elements that were already added also get a FocusListener
			container.elements.forEach((e) -> elementAdded(container, e));
			
			container.containerListeners.add(this);
		}
	}
	
	@Override
	public void focusChanged(Focusable focusable) {
		if(focusable.isFocused()) {
			if(focusedElement != null && focusedElement != focusable) {
				focusedElement.setFocused(false);
			}
			this.focusedElement = focusable;
		}
		focusListeners.forEach((listener) -> listener.focusChanged(focusable));
	}
	
	public GuiElement getMouseOver() {
		return getClickElementAt(mouseX, mouseY);
	}
	
	public boolean isMouseOver(GuiElement element) {
		return getClickElementAt(mouseX, mouseY) == element;
	}
	
	public boolean isInitialized() {
		return initialized;
	}
	
	public void back() {
		utils.setScreen(parentScreen);
	}
	
	public void close() {
		utils.setScreen(null);
	}
	
	public void onClose() {
		
	}
	
	public void onScreenOpened() {
		screenListeners.forEach((listener) -> listener.onScreenOpened(this));
	}
	
	public void setBackgroundEnabled(boolean backgroundEnabled) {
		wrapper.setBackgroundEnabled(backgroundEnabled);
	}
	
	public void setBackgroundScissorEnabled(boolean enableBackgroundScissor) {
		wrapper.setBackgroundScissorEnabled(enableBackgroundScissor);
	}
	
	public void setBackgroundScissorArea(int x, int y, int w, int h) {
		wrapper.setBackgroundScissorArea(x, y, w, h);
	}
	
	public void setBackgroundScissorArea(GuiElement element) {
		setBackgroundScissorArea(element.posX, element.posY, element.width, element.height);
	}

}

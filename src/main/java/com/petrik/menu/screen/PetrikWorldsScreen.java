package com.petrik.menu.screen;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import com.petrik.menu.mixin.ScreenAccessor;
import com.petrik.menu.mixin.WorldEntryAccessor;
import com.petrik.menu.mixin.WorldListWidgetInvoker;
import com.petrik.menu.ui.MenuButton;
import com.petrik.menu.ui.MenuButton.Kind;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelSummary;

/**
 * World picker with cards. The game's own world list stays behind it, unseen, and does the loading,
 * opening, editing and deleting, so backups and version warnings work exactly as usual.
 */
public class PetrikWorldsScreen extends SelectWorldScreen {
	private static final int GAP = 8;

	private final Screen back;
	private WorldListWidget list;
	private final List<WorldCard> cards = new ArrayList<>();
	private List<Object> shown = List.of();
	private WorldListWidget.WorldEntry chosen;
	private String chosenName;
	private MenuButton play;
	private MenuButton edit;
	private MenuButton copy;
	private MenuButton delete;
	private int scroll;

	public PetrikWorldsScreen(Screen back) {
		super(back);
		this.back = back;
	}

	@Override
	protected void init() {
		int margin = this.margin();
		String query = this.searchBox == null ? "" : this.searchBox.getText();
		int fieldWidth = Math.min(130, this.width / 3);
		this.searchBox = new TextFieldWidget(this.textRenderer, this.width - margin - fieldWidth, 16, fieldWidth, 18, this.searchBox, Text.translatable("petrik.search"));
		this.searchBox.setPlaceholder(Text.translatable("petrik.search"));
		this.searchBox.setText(query);
		this.searchBox.setChangedListener(text -> {
			this.list.setSearch(text);
			this.scroll = 0;
		});
		this.addSelectableChild(this.searchBox);

		this.play = new MenuButton(Text.translatable("petrik.play"), Kind.PRIMARY, true, b -> this.playChosen());
		this.edit = new MenuButton(Text.translatable("petrik.edit"), Kind.NORMAL, true, b -> this.chosen.edit());
		this.copy = new MenuButton(Text.translatable("petrik.copy"), Kind.NORMAL, true, b -> this.chosen.recreate());
		this.delete = new MenuButton(Text.translatable("petrik.delete"), Kind.DANGER, true, b -> this.chosen.deleteIfConfirmed());
		MenuButton backButton = new MenuButton(Text.translatable("petrik.back"), Kind.NORMAL, true, b -> this.close());
		MenuButton create = new MenuButton(Text.translatable("petrik.create"), Kind.NORMAL, true, b -> CreateWorldScreen.create(this.client, this));

		int y = this.height - 30;
		int w = Math.min(90, (this.width - margin * 2 - 5 * 4) / 6);
		backButton.place(margin, y, w, 20);
		this.edit.place(margin + w + 4, y, w, 20);
		this.copy.place(margin + (w + 4) * 2, y, w, 20);
		this.delete.place(margin + (w + 4) * 3, y, w, 20);
		int right = this.width - margin;
		this.play.place(right - w, y, w, 20);
		create.place(right - w * 2 - 4, y, w, 20);
		for (MenuButton button : List.of(backButton, this.edit, this.copy, this.delete, create, this.play)) this.addDrawableChild(button);

		this.cards.clear();
		this.shown = List.of();
		this.choose(null);
		this.list = new WorldListWidget(this, this.client, this.width, this.height, this.gridTop(), this.gridBottom(), 36, query, this.list);
		this.setInitialFocus(this.searchBox);
	}

	private int margin() {
		return Math.max(12, this.width / 18);
	}

	private int gridTop() {
		return 46;
	}

	private int gridBottom() {
		return this.height - 38;
	}

	private int cardWidth() {
		return Math.min(200, (this.width - this.margin() * 2 - GAP * 2) / 3);
	}

	private int cardHeight() {
		return this.cardWidth() * 48 / 90 + 41;
	}

	/** Follows the game's list, which fills up in the background. */
	private void syncCards() {
		WorldListWidgetInvoker invoker = (WorldListWidgetInvoker) this.list;
		List<LevelSummary> loaded = invoker.petrik$tryGet();
		if (loaded != invoker.petrik$levels()) invoker.petrik$show(loaded);
		if (this.shown.equals(this.list.children())) return;
		this.shown = List.copyOf(this.list.children());

		String keep = this.chosenName;
		for (WorldCard card : this.cards) this.remove(card);
		this.cards.clear();
		this.choose(null);
		for (Object entry : this.shown) {
			if (!(entry instanceof WorldListWidget.WorldEntry world)) continue;
			WorldCard card = new WorldCard(world, this.cardWidth(), this.cardHeight());
			this.cards.add(card);
			this.addDrawableChild(card);
			if (card.level.getName().equals(keep)) this.choose(card);
		}
		if (this.chosen == null && !this.cards.isEmpty()) this.choose(this.cards.get(0));
	}

	private void placeCards() {
		int rows = (this.cards.size() + 2) / 3;
		int content = rows * (this.cardHeight() + GAP) - GAP;
		this.scroll = Math.max(0, Math.min(this.scroll, content - (this.gridBottom() - this.gridTop())));
		for (int i = 0; i < this.cards.size(); i++) {
			WorldCard card = this.cards.get(i);
			card.setX(this.margin() + i % 3 * (this.cardWidth() + GAP));
			card.setY(this.gridTop() + i / 3 * (this.cardHeight() + GAP) - this.scroll);
		}
	}

	private void choose(WorldCard card) {
		this.chosen = card == null ? null : card.entry;
		if (card != null) this.chosenName = card.level.getName();
		boolean usable = card != null && !card.level.isUnavailable();
		this.play.active = usable;
		this.edit.active = usable;
		this.copy.active = usable;
		this.delete.active = card != null;
	}

	private void playChosen() {
		if (this.chosen != null && this.play.active) this.chosen.play();
	}

	/** The hidden list reports its own selection here; the cards keep track themselves. */
	@Override
	public void worldSelected(boolean buttonsActive, boolean deleteButtonActive) {
	}

	@Override
	public void tick() {
		this.searchBox.tick();
	}

	@Override
	public void close() {
		this.client.setScreen(this.back);
	}

	@Override
	public void removed() {
		if (this.list != null) this.list.children().forEach(WorldListWidget.Entry::close);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		this.scroll -= (int) (amount * 24);
		return true;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		this.syncCards();
		this.placeCards();
		Theme.background(context);

		int margin = this.margin();
		Text title = Text.translatable("petrik.worlds").styled(style -> style.withFont(Theme.TITLE_FONT));
		int space = this.searchBox.getX() - margin - 12;
		Theme.title(context, this.textRenderer, title, margin, 18, Theme.fit(this.textRenderer, title, space, 1.6f));
		this.searchBox.render(context, mouseX, mouseY, delta);

		if (this.cards.isEmpty()) {
			boolean loading = ((WorldListWidgetInvoker) this.list).petrik$levels() == null;
			context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable(loading ? "petrik.loading" : "petrik.nothing"),
					this.width / 2, this.height / 2 - 4, Theme.TEXT_SOFT);
		}

		boolean inside = mouseY >= this.gridTop() && mouseY < this.gridBottom();
		context.enableScissor(0, this.gridTop(), this.width, this.gridBottom());
		for (WorldCard card : this.cards) card.render(context, inside ? mouseX : -1, inside ? mouseY : -1, delta);
		context.disableScissor();

		for (Drawable drawable : List.copyOf(((ScreenAccessor) (Screen) this).petrik$drawables())) {
			if (!(drawable instanceof WorldCard)) drawable.render(context, mouseX, mouseY, delta);
		}
	}

	private final class WorldCard extends PressableWidget {
		private final WorldListWidget.WorldEntry entry;
		private final LevelSummary level;
		private final Identifier icon;
		private long lastPress;

		private WorldCard(WorldListWidget.WorldEntry entry, int width, int height) {
			super(0, 0, width, height, Text.literal(((WorldEntryAccessor) (Object) entry).petrik$level().getDisplayName()));
			WorldEntryAccessor access = (WorldEntryAccessor) (Object) entry;
			this.entry = entry;
			this.level = access.petrik$level();
			this.icon = Files.isRegularFile(this.level.getIconPath()) ? access.petrik$icon().getTextureId() : null;
		}

		@Override
		public void onPress() {
			long now = Util.getMeasuringTimeMs();
			boolean again = PetrikWorldsScreen.this.chosen == this.entry && now - this.lastPress < 300L;
			this.lastPress = now;
			PetrikWorldsScreen.this.choose(this);
			if (again) PetrikWorldsScreen.this.playChosen();
		}

		@Override
		protected boolean clicked(double mouseX, double mouseY) {
			return super.clicked(mouseX, mouseY) && mouseY >= PetrikWorldsScreen.this.gridTop() && mouseY < PetrikWorldsScreen.this.gridBottom();
		}

		@Override
		public void setFocused(boolean focused) {
			super.setFocused(focused);
			if (!focused) return;
			int top = PetrikWorldsScreen.this.gridTop();
			int bottom = PetrikWorldsScreen.this.gridBottom();
			if (this.getY() + this.height > bottom) PetrikWorldsScreen.this.scroll += this.getY() + this.height - bottom;
			if (this.getY() < top) PetrikWorldsScreen.this.scroll -= top - this.getY();
		}

		@Override
		protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
			int x = this.getX();
			int y = this.getY();
			int w = this.width;
			int picture = w * 48 / 90;
			boolean chosen = PetrikWorldsScreen.this.chosen == this.entry;
			Theme.box(context, x, y, w, this.height, chosen ? Theme.COPPER : this.isSelected() ? Theme.MINT : Theme.LINE,
					this.isSelected() ? Theme.PANEL_HOVER : Theme.PANEL);
			if (this.icon != null) {
				// Middle strip of the square world picture.
				context.drawTexture(this.icon, x + 1, y + 1, w - 2, picture, 0f, 15f, 64, 34, 64, 64);
			} else {
				context.drawTexture(Theme.SCENE, x + 1, y + 1, w - 2, picture, 180f, 80f, 140, 75, 320, 180);
			}

			var renderer = PetrikWorldsScreen.this.textRenderer;
			int textY = y + picture + 5;
			context.drawText(renderer, renderer.trimToWidth(this.level.getDisplayName(), w - 12), x + 6, textY, Theme.TEXT, false);
			context.drawText(renderer, Theme.ago(this.level.getLastPlayed()), x + 6, textY + 11, Theme.TEXT_SOFT, false);
			Text mode = this.level.isUnavailable() ? Text.translatable("petrik.unavailable")
					: this.level.isHardcore() ? Text.translatable("gameMode.hardcore") : this.level.getGameMode().getTranslatableName();
			context.drawText(renderer, mode, x + 6, textY + 22, this.level.isUnavailable() ? Theme.DANGER : Theme.MINT, false);
		}

		@Override
		protected void appendClickableNarrations(NarrationMessageBuilder builder) {
			this.appendDefaultNarrations(builder);
		}
	}
}

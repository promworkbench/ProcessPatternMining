package org.processmining.patternmining.visualization.descriptors;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.prefs.Preferences;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.visualization.BarChart;

/**
 * Shows a {@link PatternSetDescription}: each descriptor on its own card. The single numbers are small cards in
 * the rows at the top; the other cards follow below them, all of the same size, next to each other for as far as the
 * width allows. A card grows with its content up to a fixed size; larger content scrolls within the card. How a
 * descriptor is shown is decided by the {@link DescriptorPresenters}, which also give it its title and explanation.
 * The user chooses which cards are shown and drags them into the order they like within their group; both choices
 * are remembered.
 * <p>
 * The panel can also show cards that do not belong to a description, see {@link #DescriptionPanel(String, Consumer)}.
 */
public class DescriptionPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final Preferences PREFERENCES = Preferences.userNodeForPackage(DescriptionPanel.class);
	/** Prefix of the preference that says whether the descriptor with a key id is shown. */
	private static final String SHOWN = "shown.";
	/** The preference with the key ids in the order of their cards, separated by commas. */
	private static final String ORDER = "order";

	private static final Color HELP_COLOR = new Color(70, 120, 180);
	private static final Color CARD_COLOR = Color.WHITE;
	private static final Color CARD_BORDER = new Color(210, 214, 220);
	/** Room below and to the right of a card for its shadow. */
	private static final int SHADOW = 3;
	private static final int ARC = 10;
	/** Space between two cards. */
	private static final int GAP = 10;
	/** The largest size of the content of a card other than a tile; larger content scrolls within the card. */
	private static final Dimension MAX_CONTENT = new Dimension(520, 360);

	/** The description that is shown, or {@code null} if the cards are added by {@link #cards}. */
	private final PatternSetDescription description;
	private final Consumer<DescriptionPanel> cards;
	/** The preference with the order of the cards of this panel. */
	private final String orderPreference;
	/** Without a description: the title and the explanation of each card, for the chooser. */
	private final Map<String, String[]> choices = new LinkedHashMap<>();
	private final Board board = new Board();
	private final Map<String, JPanel> cardsById = new HashMap<>();
	/** The key ids of all cards, hidden ones included, in the order of the cards. */
	private final List<String> order = new ArrayList<>();
	/** The key ids of the cards that show a single number. */
	private final Set<String> tiles = new HashSet<>();

	public DescriptionPanel(PatternSetDescription description) {
		this(description, null, ORDER);
	}

	/**
	 * Cards that do not belong to a description.
	 *
	 * @param name
	 *            keeps the order of these cards apart from that of other panels
	 * @param cards
	 *            adds the cards with {@link #addTile(String, String, String, Number)} and
	 *            {@link #addSection(String, String, String, JComponent)}, each time they are built; their ids must
	 *            differ from those of other panels
	 */
	public DescriptionPanel(String name, Consumer<DescriptionPanel> cards) {
		this(null, cards, ORDER + "." + name);
	}

	private DescriptionPanel(PatternSetDescription description, Consumer<DescriptionPanel> cards,
			String orderPreference) {
		super(new BorderLayout());
		this.description = description;
		this.cards = cards;
		this.orderPreference = orderPreference;
		JButton customize = new JButton("Customize");
		customize.setToolTipText("Choose which cards are shown. To move a card, drag it to its new place.");
		customize.addActionListener(event -> chooser().show(customize, 0, customize.getHeight()));
		JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
		bar.add(customize);
		add(bar, BorderLayout.NORTH);
		add(new JScrollPane(board), BorderLayout.CENTER);
		showDescriptors();
	}

	/** Whether the user wants to see the descriptor; everything is shown until it is switched off. */
	public static boolean isShown(DescriptorKey<?> key) {
		return PREFERENCES.getBoolean(SHOWN + key.getId(), true);
	}

	/** Builds the cards again and puts them in the remembered order; cards that have no place yet come last. */
	private void showDescriptors() {
		cardsById.clear();
		order.clear();
		tiles.clear();
		choices.clear();
		if (description == null) {
			cards.accept(this);
		} else {
			for (DescriptorKey<?> key : description.getKeys()) {
				DescriptorPresenters.present(key, description, this);
			}
		}
		List<String> remembered = Arrays.asList(PREFERENCES.get(orderPreference, "").split(","));
		order.sort(Comparator.comparingInt(
				id -> remembered.contains(id) ? remembered.indexOf(id) : Integer.MAX_VALUE));
		arrange();
	}

	private void arrange() {
		board.removeAll();
		for (boolean tile : new boolean[] { true, false }) {
			for (String id : order) {
				if (tiles.contains(id) == tile && PREFERENCES.getBoolean(SHOWN + id, true)) {
					board.add(cardsById.get(id));
				}
			}
			if (tile) {
				board.tileCount = board.getComponentCount();
			}
		}
		board.revalidate();
		board.repaint();
	}

	/** A check box per descriptor of the description, or per card if there is no description. */
	private JPopupMenu chooser() {
		JPopupMenu menu = new JPopupMenu();
		if (description == null) {
			choices.forEach((id, choice) -> menu.add(choice(id, choice[0], choice[1])));
		} else {
			for (DescriptorKey<?> key : description.getKeys()) {
				menu.add(choice(key.getId(), DescriptorPresenters.title(key), DescriptorPresenters.help(key)));
			}
		}
		menu.addSeparator();
		JMenuItem reset = new JMenuItem("Reset the order of the cards");
		reset.addActionListener(event -> {
			PREFERENCES.remove(orderPreference);
			showDescriptors();
		});
		menu.add(reset);
		return menu;
	}

	private JCheckBoxMenuItem choice(String id, String title, String help) {
		JCheckBoxMenuItem item = new JCheckBoxMenuItem(title, PREFERENCES.getBoolean(SHOWN + id, true));
		item.setToolTipText(wrapped(help));
		item.addActionListener(event -> {
			PREFERENCES.putBoolean(SHOWN + id, item.isSelected());
			showDescriptors();
		});
		return item;
	}

	public void addTile(DescriptorKey<?> key, Number value) {
		addTile(key.getId(), DescriptorPresenters.title(key), DescriptorPresenters.help(key), value);
	}

	/**
	 * Adds a single number on a small card.
	 *
	 * @param id
	 *            remembers the place of the card and whether it is shown
	 * @param help
	 *            explains the number, or {@code null}
	 */
	public void addTile(String id, String title, String help, Number value) {
		JPanel tile = card(new BorderLayout(0, 2));
		JLabel number = new JLabel(format(value));
		number.setFont(number.getFont().deriveFont(Font.BOLD, 26f));
		tile.add(number, BorderLayout.CENTER);
		tile.add(header(title, help, Font.PLAIN), BorderLayout.SOUTH);
		tiles.add(id);
		addChoice(id, title, help);
		addCard(id, tile);
	}

	/**
	 * @param counts
	 *            count per category, in the order the bars should appear
	 */
	public void addChart(DescriptorKey<?> key, Map<String, Integer> counts) {
		addSection(key, new BarChart(counts));
	}

	/** Adds any component on a card of its own, under the title of the descriptor. */
	public void addSection(DescriptorKey<?> key, JComponent component) {
		addSection(key.getId(), DescriptorPresenters.title(key), DescriptorPresenters.help(key), component);
	}

	/**
	 * Adds a card that is not tied to one descriptor, such as one card for several descriptors.
	 *
	 * @param id
	 *            remembers the place of the card; must differ from the ids of the descriptor keys
	 */
	public void addSection(String id, String title, String help, JComponent component) {
		JPanel card = card(new BorderLayout(0, 8));
		card.add(header(title, help, Font.BOLD), BorderLayout.NORTH);
		card.add(capped(transparent(component)), BorderLayout.CENTER);
		addChoice(id, title, help);
		addCard(id, card);
	}

	/**
	 * The content in a scroll pane that is as large as the content, but at most {@link #MAX_CONTENT}; beyond that the
	 * content scrolls. The wheel scrolls the content while it can and the overview otherwise.
	 */
	private static JScrollPane capped(JComponent content) {
		JScrollPane scroll = new JScrollPane(content) {

			private static final long serialVersionUID = 1L;

			@Override
			public Dimension getPreferredSize() {
				Dimension size = content.getPreferredSize();
				int bar = UIManager.getInt("ScrollBar.width") > 0 ? UIManager.getInt("ScrollBar.width") : 16;
				boolean tall = size.height > MAX_CONTENT.height;
				boolean wide = size.width + (tall ? bar : 0) > MAX_CONTENT.width;
				return new Dimension(Math.min(size.width + (tall ? bar : 0), MAX_CONTENT.width),
						Math.min(size.height + (wide ? bar : 0), MAX_CONTENT.height));
			}
		};
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.setWheelScrollingEnabled(false);
		scroll.addMouseWheelListener(event -> {
			JScrollBar bar = scroll.getVerticalScrollBar();
			int step = event.getUnitsToScroll() * 16;
			boolean canScroll = bar.isVisible() && (step < 0 ? bar.getValue() > bar.getMinimum()
					: bar.getValue() + bar.getVisibleAmount() < bar.getMaximum());
			if (canScroll) {
				bar.setValue(bar.getValue() + step);
			} else {
				Container parent = scroll.getParent();
				parent.dispatchEvent(SwingUtilities.convertMouseEvent(scroll, event, parent));
			}
		});
		return scroll;
	}

	/** Without a description, every card can be switched off on its own. */
	private void addChoice(String id, String title, String help) {
		if (description == null) {
			choices.put(id, new String[] { title, help });
		}
	}

	/** Registers the card and lets the user drag it to another place. */
	private void addCard(String id, JPanel card) {
		card.setName(id);
		cardsById.put(id, card);
		order.add(id);
		MouseAdapter mover = new MouseAdapter() {
			@Override
			public void mouseDragged(MouseEvent event) {
				card.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
				move(card, event, false);
			}

			@Override
			public void mouseReleased(MouseEvent event) {
				card.setCursor(null);
				if (board.marker != null) {
					move(card, event, true);
				}
			}
		};
		card.addMouseListener(mover);
		card.addMouseMotionListener(mover);
	}

	/**
	 * The dragged card goes next to the card of its group that is nearest to the pointer: before it if the pointer is in
	 * its left half, after it otherwise. While dragging, a line marks that place.
	 */
	private void move(JPanel card, MouseEvent event, boolean drop) {
		Point pointer = SwingUtilities.convertPoint(card, event.getPoint(), board);
		Component nearest = null;
		long nearestDistance = Long.MAX_VALUE;
		for (Component other : board.getComponents()) {
			Rectangle bounds = other.getBounds();
			long dx = Math.max(0, Math.max(bounds.x - pointer.x, pointer.x - bounds.x - bounds.width));
			long dy = Math.max(0, Math.max(bounds.y - pointer.y, pointer.y - bounds.y - bounds.height));
			if (other != card && tiles.contains(other.getName()) == tiles.contains(card.getName())
					&& dx * dx + dy * dy < nearestDistance) {
				nearest = other;
				nearestDistance = dx * dx + dy * dy;
			}
		}
		board.marker = null;
		if (nearest != null) {
			Rectangle bounds = nearest.getBounds();
			boolean before = pointer.x < bounds.x + bounds.width / 2;
			if (drop) {
				order.remove(card.getName());
				order.add(order.indexOf(nearest.getName()) + (before ? 0 : 1), card.getName());
				PREFERENCES.put(orderPreference, String.join(",", order));
				arrange();
			} else {
				board.marker = new Rectangle(before ? bounds.x - GAP / 2 - 1 : bounds.x + bounds.width + GAP / 2 - 2,
						bounds.y, 3, bounds.height - SHADOW);
			}
		}
		board.repaint();
	}

	/** A panel drawn as a white rounded box with a thin border and a soft shadow. */
	private static JPanel card(LayoutManager layout) {
		JPanel card = new JPanel(layout) {

			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int width = getWidth() - SHADOW - 1;
				int height = getHeight() - SHADOW - 1;
				for (int i = SHADOW; i > 0; i--) {
					g2.setColor(new Color(0, 0, 0, 14));
					g2.fillRoundRect(i, i, width, height, ARC, ARC);
				}
				g2.setColor(CARD_COLOR);
				g2.fillRoundRect(0, 0, width, height, ARC, ARC);
				g2.setColor(CARD_BORDER);
				g2.drawRoundRect(0, 0, width, height, ARC, ARC);
				g2.dispose();
			}
		};
		card.setOpaque(false);
		card.setBorder(BorderFactory.createEmptyBorder(10, 14, 10 + SHADOW, 14 + SHADOW));
		return card;
	}

	/** Lets the card show through the panels of the component. */
	private static <C extends Component> C transparent(C component) {
		if (component instanceof JPanel) {
			((JPanel) component).setOpaque(false);
		}
		if (component instanceof Container) {
			for (Component child : ((Container) component).getComponents()) {
				transparent(child);
			}
		}
		return component;
	}

	/** The title of the card and, if it has an explanation, a mark that shows it on hover and on click. */
	private static JComponent header(String text, String explanation, int fontStyle) {
		JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		JLabel title = new JLabel(text);
		title.setFont(title.getFont().deriveFont(fontStyle));
		header.add(title);
		String help = wrapped(explanation);
		if (help != null) {
			JLabel mark = new JLabel("?");
			mark.setFont(mark.getFont().deriveFont(Font.BOLD, 10f));
			mark.setForeground(HELP_COLOR);
			mark.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(HELP_COLOR, 1, true),
					BorderFactory.createEmptyBorder(0, 4, 0, 4)));
			mark.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			mark.setToolTipText(help);
			mark.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent event) {
					JLabel text = new JLabel(help);
					text.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
					JPopupMenu popup = new JPopupMenu();
					popup.add(text);
					popup.show(mark, 0, mark.getHeight() + 2);
				}
			});
			header.add(Box.createHorizontalStrut(6));
			header.add(mark);
		}
		header.setOpaque(false);
		return header;
	}

	/** The text as HTML that wraps at a readable width, or {@code null} if there is none. */
	private static String wrapped(String text) {
		return text == null ? null : "<html><div style='width:260px'>" + text + "</div></html>";
	}

	private static String format(Number value) {
		double d = value.doubleValue();
		return d == Math.rint(d) ? String.valueOf((long) d) : String.format("%.2f", d);
	}

	/**
	 * Holds the cards: first the tiles, then the other cards, which start on a new row and all get the size of the
	 * largest of them. It is as wide as the scroll pane it is in, puts the cards in rows from left to right and starts a
	 * new row when the next card does not fit.
	 */
	private static final class Board extends JPanel implements Scrollable, LayoutManager {

		private static final long serialVersionUID = 1L;

		/** Where a dragged card would be put, or {@code null} if no card is dragged. */
		private Rectangle marker;
		/** The number of tiles; they are the first components. */
		private int tileCount;

		Board() {
			setLayout(this);
			setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));
		}

		@Override
		public void paint(Graphics g) {
			super.paint(g);
			if (marker != null) {
				g.setColor(HELP_COLOR);
				g.fillRect(marker.x, marker.y, marker.width, marker.height);
			}
		}

		/** The size the cards need in rows of at most the width; with {@code place}, the cards are also put there. */
		private Dimension rows(int width, boolean place) {
			Insets insets = getInsets();
			int x = insets.left;
			int y = insets.top;
			int rowHeight = 0;
			int widest = 0;
			Dimension largest = new Dimension();
			for (int i = tileCount; i < getComponentCount(); i++) {
				Dimension size = getComponent(i).getPreferredSize();
				largest.setSize(Math.max(largest.width, size.width), Math.max(largest.height, size.height));
			}
			for (int i = 0; i < getComponentCount(); i++) {
				Component card = getComponent(i);
				Dimension size = i < tileCount ? card.getPreferredSize() : largest;
				if (x > insets.left && (i == tileCount || x + size.width > width - insets.right)) {
					x = insets.left;
					y += rowHeight + GAP;
					rowHeight = 0;
				}
				if (place) {
					card.setBounds(x, y, size.width, size.height);
				}
				x += size.width + GAP;
				rowHeight = Math.max(rowHeight, size.height);
				widest = Math.max(widest, x - GAP);
			}
			return new Dimension(widest + insets.right, y + rowHeight + insets.bottom);
		}

		@Override
		public Dimension preferredLayoutSize(Container parent) {
			// the scroll pane sets the width before it asks for the height
			Container viewport = getParent();
			return rows(viewport == null || viewport.getWidth() == 0 ? Integer.MAX_VALUE : viewport.getWidth(), false);
		}

		@Override
		public Dimension minimumLayoutSize(Container parent) {
			return preferredLayoutSize(parent);
		}

		@Override
		public void layoutContainer(Container parent) {
			rows(getWidth(), true);
		}

		@Override
		public void addLayoutComponent(String name, Component component) {
		}

		@Override
		public void removeLayoutComponent(Component component) {
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
			return visible.height;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}
}

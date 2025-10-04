import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class RSSFeedReader extends JFrame {
    private DefaultListModel<RSSFeedItem> listModel;
    private JList<RSSFeedItem> rssList;
    private JTextPane descriptionPane;

    public RSSFeedReader() {
        setTitle("RSS Feed Reader");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create a menu bar for switching between RSS feeds
        JMenuBar menuBar = new JMenuBar();
        JMenu feedMenu = new JMenu("Feeds");
        JMenuItem ndtvMenuItem = new JMenuItem("NDTV News");
        JMenuItem cnbcMenuItem = new JMenuItem("CNBC News");
        JMenuItem zeebizMenuItem = new JMenuItem("ZeeBiz News");
        JMenuItem zeenewsMenuItem = new JMenuItem("Zee News");
        JMenuItem news18MenuItem = new JMenuItem("News18");
        JMenuItem theHinduMenuItem = new JMenuItem("The Hindu");
        JMenuItem indianExpressMenuItem = new JMenuItem("Indian Express");
        JMenuItem indiaTodayMenuItem = new JMenuItem("India Today");

        feedMenu.add(ndtvMenuItem);
        feedMenu.add(cnbcMenuItem);
        feedMenu.add(zeebizMenuItem);
        feedMenu.add(zeenewsMenuItem);
        feedMenu.add(news18MenuItem);
        feedMenu.add(theHinduMenuItem);
        feedMenu.add(indianExpressMenuItem);
        feedMenu.add(indiaTodayMenuItem);
        menuBar.add(feedMenu);
        setJMenuBar(menuBar);

        // Add action listeners for menu items to change feeds
        ndtvMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://timesofindia.indiatimes.com/rssfeedstopstories.cms");
            }
        });

        cnbcMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://search.cnbc.com/rs/search/combinedcms/view.xml?partnerId=wrss01&id=100003114");
            }
        });

        zeebizMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://www.zeebiz.com/india-economy.xml");
            }
        });

        zeenewsMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://zeenews.india.com/rss/india-national-news.xml");
            }
        });

        news18MenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://www.news18.com/rss/india.xml");
            }
        });

        theHinduMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://www.thehindu.com/news/national/?service=rss");
            }
        });

        indianExpressMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://indianexpress.com/feed/");
            }
        });

        indiaTodayMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fetchRSSFeed("https://www.indiatoday.in/rss/1206578");
            }
        });

        // Add labels for instructions or descriptions
        JLabel instructionsLabel = new JLabel("Select a news item to view details:");
        instructionsLabel.setHorizontalAlignment(JLabel.CENTER);
        JLabel sourceLabel = new JLabel("");
        sourceLabel.setHorizontalAlignment(JLabel.RIGHT);

        // Initialize the list model
        listModel = new DefaultListModel<>();

        // Create the RSS list
        rssList = new JList<>(listModel);
        rssList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rssList.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    displayDescription();
                }
            }
        });

        JScrollPane listScrollPane = new JScrollPane(rssList);

        // Create the description pane
        descriptionPane = new JTextPane();
        descriptionPane.setContentType("text/html");
        descriptionPane.setEditable(false);
        JScrollPane descScrollPane = new JScrollPane(descriptionPane);

        // Create a split pane for the list and description
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScrollPane, descScrollPane);
        splitPane.setResizeWeight(0.3);

        // Add components to the frame
        add(instructionsLabel, BorderLayout.NORTH);
        add(sourceLabel, BorderLayout.SOUTH);
        add(splitPane);

        // Fetch the NDTV News RSS feed by default
        fetchRSSFeed("https://timesofindia.indiatimes.com/rssfeedstopstories.cms");
    }

    private void fetchRSSFeed(String feedUrl) {
        try {
            Document doc = Jsoup.connect(feedUrl).get();

            Elements items = doc.select("item");

            List<RSSFeedItem> feedItems = new ArrayList<>();
            for (Element item : items) {
                String title = item.select("title").text();
                String link = item.select("link").text();
                String description = item.select("description").text(); // Extract description
                feedItems.add(new RSSFeedItem(title, link, description)); // Store in RSSFeedItem
            }

            SwingUtilities.invokeLater(() -> {
                listModel.removeAllElements();
                for (RSSFeedItem item : feedItems) {
                    listModel.addElement(item);
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void displayDescription() {
        RSSFeedItem selected = rssList.getSelectedValue();
        if (selected != null) {
            // Use the description from RSSFeedItem
            String descriptionText = selected.getDescription();

            if (descriptionText != null && !descriptionText.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    descriptionPane.setText(descriptionText);
                });
            } else {
                // Handle the case where the description is empty or not found
                SwingUtilities.invokeLater(() -> {
                    descriptionPane.setText("No description available for this news item.");
                });
            }
        }
    }

    class RSSFeedItem {
        private String title;
        private String link;
        private String description;

        public RSSFeedItem(String title, String link, String description) {
            this.title = title;
            this.link = link;
            this.description = description;
        }

        public String getTitle() {
            return title;
        }

        public String getLink() {
            return link;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RSSFeedReader reader = new RSSFeedReader();
            reader.setVisible(true);
        });
    }
}

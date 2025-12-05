package ellis;

import net.runelite.client.ui.PluginPanel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class GearCheckPluginPanel extends PluginPanel
{
	public GearCheckPluginPanel()
	{
		super(false);
		setLayout(new BorderLayout());

		JPanel container = new JPanel();
		container.setLayout(new GridBagLayout());

		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.HORIZONTAL;
		c.gridx = 0;
		c.gridy = 0;
		c.weightx = 1;
		c.insets = new Insets(10, 10, 10, 10);

		JLabel titleLabel = new JLabel("Gear Check Plugin");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
		titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
		container.add(titleLabel, c);

		c.gridy++;
		JLabel instructionLabel = new JLabel("<html><center>Type !gearc in chat to check your equipped gear.<br><br>Configure channel settings in the RuneLite settings panel.</center></html>");
		instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
		container.add(instructionLabel, c);

		add(container, BorderLayout.NORTH);
	}
}

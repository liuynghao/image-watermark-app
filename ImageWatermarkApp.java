import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;

public class ImageWatermarkApp {
    private static String dateTime = "";
    private static int fontSize = 20;
    private static Color watermarkColor = Color.RED;
    private static int position = 0; // 0: Top-left, 1: Center, 2: Bottom-right

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Image Watermark Application");
        System.out.print("Please enter image file path: ");
        String imagePath = scanner.nextLine();

        File imageFile = new File(imagePath);
        if (!imageFile.exists() || !imageFile.isFile()) {
            System.out.println("Error: Image file not found!");
            scanner.close();
            return;
        }

        // Get EXIF date time
        getDateTimeFromExif(imagePath);
        if (dateTime.isEmpty()) {
            System.out.println("Warning: Cannot get EXIF date. Using current date instead.");
            dateTime = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        }
        System.out.println("Watermark text: " + dateTime);

        // Get font size from user
        System.out.print("Please enter font size (default 20): ");
        String fontSizeInput = scanner.nextLine();
        if (!fontSizeInput.isEmpty()) {
            try {
                fontSize = Integer.parseInt(fontSizeInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid font size. Using default (20).");
            }
        }
        System.out.println("Font size: " + fontSize);

        // Get color from user
        System.out.println("Please select watermark color:");
        System.out.println("1. Red");
        System.out.println("2. Blue");
        System.out.println("3. Green");
        System.out.println("4. Black");
        System.out.print("Enter color number (default 1): ");
        String colorInput = scanner.nextLine();
        if (!colorInput.isEmpty()) {
            try {
                int colorChoice = Integer.parseInt(colorInput);
                switch (colorChoice) {
                    case 1: watermarkColor = Color.RED; break;
                    case 2: watermarkColor = Color.BLUE; break;
                    case 3: watermarkColor = Color.GREEN; break;
                    case 4: watermarkColor = Color.BLACK; break;
                    default: System.out.println("Invalid color choice. Using default (Red).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid color choice. Using default (Red).");
            }
        }
        System.out.println("Watermark color: " + watermarkColor.toString());

        // Get position from user
        System.out.println("Please select watermark position:");
        System.out.println("1. Top-left");
        System.out.println("2. Center");
        System.out.println("3. Bottom-right");
        System.out.print("Enter position number (default 1): ");
        String positionInput = scanner.nextLine();
        if (!positionInput.isEmpty()) {
            try {
                int positionChoice = Integer.parseInt(positionInput);
                if (positionChoice >= 1 && positionChoice <= 3) {
                    position = positionChoice - 1;
                } else {
                    System.out.println("Invalid position choice. Using default (Top-left).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid position choice. Using default (Top-left).");
            }
        }
        String positionText = (position == 0) ? "Top-left" : (position == 1) ? "Center" : "Bottom-right";
        System.out.println("Watermark position: " + positionText);

        // Process image
        processImage(imageFile);

        scanner.close();
    }

    private static void processImage(File imageFile) {
        try {
            // Read image
            BufferedImage image = ImageIO.read(imageFile);
            BufferedImage watermarkedImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = watermarkedImage.createGraphics();

            // Draw original image
            g2d.drawImage(image, 0, 0, null);

            // Set font and color
            g2d.setFont(new Font("Arial", Font.BOLD, fontSize));
            g2d.setColor(watermarkColor);

            // Calculate watermark position
            int x = 0, y = 0;
            int textWidth = g2d.getFontMetrics().stringWidth(dateTime);
            int textHeight = g2d.getFontMetrics().getHeight();

            switch (position) {
                case 0: // Top-left
                    x = 10;
                    y = textHeight;
                    break;
                case 1: // Center
                    x = (image.getWidth() - textWidth) / 2;
                    y = (image.getHeight() + textHeight) / 2;
                    break;
                case 2: // Bottom-right
                    x = image.getWidth() - textWidth - 10;
                    y = image.getHeight() - 10;
                    break;
            }

            // Add watermark
            g2d.drawString(dateTime, x, y);
            g2d.dispose();

            // Create output directory
            String parentDir = imageFile.getParent();
            File outputDir = new File(parentDir + File.separator + "_watermark");
            if (!outputDir.exists()) {
                outputDir.mkdir();
            }

            // Save watermarked image
            String fileName = imageFile.getName();
            String outputPath = outputDir.getAbsolutePath() + File.separator + fileName;
            String formatName = fileName.substring(fileName.lastIndexOf(".") + 1);
            ImageIO.write(watermarkedImage, formatName, new File(outputPath));

            // Print watermark information
            System.out.println("\n=== Watermark Information ===");
            System.out.println("Image processed: " + imageFile.getAbsolutePath());
            System.out.println("Watermark text: " + dateTime);
            System.out.println("Font size: " + fontSize);
            System.out.println("Color: " + watermarkColor.toString());
            String posText = (position == 0) ? "Top-left" : (position == 1) ? "Center" : "Bottom-right";
            System.out.println("Position: " + posText);
            System.out.println("Watermarked image saved to: " + outputPath);
            System.out.println("============================");

        } catch (IOException e) {
            System.out.println("Error processing image: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void getDateTimeFromExif(String imagePath) {
        try {
            File file = new File(imagePath);
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (directory != null) {
                Date date = directory.getDate(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);
                if (date != null) {
                    dateTime = new SimpleDateFormat("yyyy-MM-dd").format(date);
                }
            }
        } catch (ImageProcessingException | IOException e) {
            System.out.println("Error reading EXIF data: " + e.getMessage());
        }
    }
}
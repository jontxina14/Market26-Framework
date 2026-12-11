package businessLogic;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import dataAccess.HibernateDataAccess;
import domain.Comment;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

/**
 * It implements the business logic.
 */
public class BLFacadeImplementation implements BLFacade {

	private static final String basePath = "src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		dbManager = da;
	}

	/**
	 * {@inheritDoc}
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate,
			String sellerEmail, File file)
					throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getSales(String desc) {
		return dbManager.getSales(desc);
	}

	/**
	 * {@inheritDoc}
	 */
	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	public void close() {
		dbManager.close();
	}

	/**
	 * {@inheritDoc}
	 */
	public void initializeBD() {
		dbManager.initializeDB();
	}

	/**
	 * {@inheritDoc}
	 */
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	public boolean isRegistered(String email) { 
		return dbManager.isRegistered(email); 
	}

	public Seller login(String email, String pass) { 
		return dbManager.login(email, pass); 
	}
	
	public void register(Seller user) { 
		dbManager.register(user); 
	}
	
	public List<Sale> getPublishedSales(String desc, Date pubDate, String excludeEmail) {
		return dbManager.getPublishedSales(desc, pubDate, excludeEmail);
	}

	public List<Sale> getSalesBySeller(String email, String filter) {
		return dbManager.getSalesBySeller(email, filter);
	}
	
	public Comment addComment(int saleNumber, String authorEmail, String text) {
		return dbManager.addComment(saleNumber, authorEmail, text);
	}

	public List<Comment> getComments(int saleNumber) {
		return dbManager.getComments(saleNumber);
	}
	
	public List<Sale> getPublishedSalesByPrice(float maxPrice, Date pubDate, String excludeEmail) {
		return dbManager.getPublishedSalesByPrice(maxPrice, pubDate, excludeEmail);
	}
}
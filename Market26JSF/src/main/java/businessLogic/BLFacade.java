package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Comment;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;


import java.awt.Image;

/**
 * Interface that specifies the business logic.
 */

public interface BLFacade  {


	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title of the product
	 * @param description of the product
	 * @param status 
	 * @param selling price
	 * @param category of a product
	 * @param publicationDate
	 * @return Sale
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;


	/**
	 * This method retrieves the products that contain desc
	 * 
	 * @param desc the text to search
	 * @return collection of sales that contain desc 
	 */
	public List<Sale> getSales(String desc);


	/**
	 * This method calls the data access to initialize the database with some sellers and products.
	 * It is only invoked  when the option "initialize" is declared in the tag dataBaseOpenMode of resources/config.xml file
	 */	
	public void initializeBD();


	public Image downloadImage(String imageName);
	
	public boolean isRegistered(String email);
	
	public Seller login(String email, String pass);
	
	public void register(Seller user);
	
	public void close();
	
	public List<Sale> getPublishedSales(String desc, Date pubDate, String excludeEmail);
	
	public List<Sale> getSalesBySeller(String email, String filter);
	
	public Comment addComment(int saleNumber, String authorEmail, String text);
	
	public List<Comment> getComments(int saleNumber);
	
	public List<Sale> getPublishedSalesByPrice(float maxPrice, Date pubDate, String excludeEmail);

}
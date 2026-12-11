package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;
import configuration.UtilDate;
import domain.Comment;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.persistence.EntityManager;
import util.JPAUtil;

public class HibernateDataAccess {

	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
		System.out.println("HibernateDataAccess created");
		initializeDB();
	}

	/**
	 * Initializes the database with some sellers and sales.
	 * Only inserts data if there are no sellers yet.
	 */
	public void initializeDB() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Long count = em.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			if (count > 0) {
				em.getTransaction().commit();
				System.out.println("Db already initialized");
				return;
			}

			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", "123");
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga","123");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller","123");

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 2, 10, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 2, 20, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 1, 175, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);

			em.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			throw new RuntimeException("Error initializing DB", e);
		} finally {
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		System.out.println(">> HibernateDataAccess: createSale=> title= " + title + " seller=" + sellerEmail);

		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException("ERROR, inongo parametrorik ezin da null izan");

		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException("ERROR, data gaur baino beranduago izan behar da");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller == null) {
				em.getTransaction().rollback();
				return null;
			}
			if (seller.doesSaleExists(title)) {
				em.getTransaction().rollback();
				throw new SaleAlreadyExistException("ERROR, Eskaintza existizen da");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			em.persist(sale);

			em.getTransaction().commit();
			System.out.println("sale stored " + sale + " " + seller);
			return sale;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales=> desc= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			List<Sale> res = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1", Sale.class).setParameter(1, "%" + desc + "%").getResultList();
			em.getTransaction().commit();
			return res;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}	

	public List<Sale> getPublishedSales(String desc, Date pubDate, String excludeEmail) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			String query = "SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <= ?2";
			if (excludeEmail != null) {
				query += " AND s.seller.email <> ?3";
			}
			var res = em.createQuery(query, Sale.class).setParameter(1, "%" + desc + "%").setParameter(2, pubDate);
			if (excludeEmail != null) {
				res.setParameter(3, excludeEmail);
			}
			return res.getResultList();
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSalesBySeller(String email, String filter) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.createQuery("SELECT s FROM Sale s WHERE s.seller.email = ?1 AND s.title LIKE ?2 ORDER BY s.pubDate DESC",Sale.class).setParameter(1, email).setParameter(2, "%" + filter + "%").getResultList();
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}
	
	public List<Sale> getPublishedSalesByPrice(float maxPrice, Date pubDate, String excludeEmail) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			String jpql = "SELECT s FROM Sale s WHERE s.price <= ?1 AND s.pubDate <= ?2";
			if (excludeEmail != null) {
				jpql += " AND s.seller.email <> ?3";
			}
			jpql += " ORDER BY s.price ASC";
			var q = em.createQuery(jpql, Sale.class).setParameter(1, maxPrice).setParameter(2, pubDate);
			if (excludeEmail != null) {
				q.setParameter(3, excludeEmail);
			}
			return q.getResultList();
		} finally {
			em.close();
		}
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {

		}
		return targetImg;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}

	public boolean isRegistered(String email) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.find(Seller.class, email) != null;
		} finally {
			em.close();
		}
	}

	public Seller login(String email, String pass) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			List<Seller> users = em
					.createQuery("SELECT s FROM Seller s WHERE s.email = ?1 AND s.password = ?2", Seller.class)
					.setParameter(1, email)
					.setParameter(2, pass)
					.getResultList();
			if(users.isEmpty()) {
				return null;
			}else {
				return users.get(0);
			}
		} finally {
			em.close();
		}
	}

	public void register(Seller user) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(user);
			em.getTransaction().commit();
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}
	
	public Comment addComment(int saleNumber, String authorEmail, String text) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Sale sale = em.find(Sale.class, saleNumber);
			Seller author = em.find(Seller.class, authorEmail);
			if (sale == null || author == null) {
				em.getTransaction().rollback();
				return null;
			}
			Comment c = new Comment(text, new Date(), author, sale);
			em.persist(c);
			em.getTransaction().commit();
			return c;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Comment> getComments(int saleNumber) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.createQuery("SELECT c FROM Comment c WHERE c.sale.saleNumber = ?1 ORDER BY c.date DESC",Comment.class).setParameter(1, saleNumber).getResultList();
		} finally {
			em.close();
		}
	}
	public void close() {

	}
}
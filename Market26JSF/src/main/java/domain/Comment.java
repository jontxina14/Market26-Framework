package domain;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.*;

@Entity
public class Comment implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue
	private Integer id;
	private String text;
	private Date date;
	@ManyToOne
	private Seller author;
	@ManyToOne
	private Sale sale;

	public Comment() { }

	public Comment(String text, Date date, Seller author, Sale sale) {
		this.text = text;
		this.date = date;
		this.author = author;
		this.sale = sale;
	}

	public Integer getId() { return id; }
	public String getText() { return text; }
	public void setText(String text) { this.text = text; }
	public Date getDate() { return date; }
	public void setDate(Date date) { this.date = date; }
	public Seller getAuthor() { return author; }
	public void setAuthor(Seller author) { this.author = author; }
	public Sale getSale() { return sale; }
	public void setSale(Sale sale) { this.sale = sale; }

	@Override
	public String toString() { return id + ";" + text; }
}
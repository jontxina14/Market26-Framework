package bean;

import java.io.Serializable;
import java.util.List;

import businessLogic.BLFacade;
import domain.Comment;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("commentBean")
@ViewScoped
public class CommentBean implements Serializable {

	BLFacade facadeBL = FacadeBean.getBusinessLogic();
	
	private static final long serialVersionUID = 1L;

	@Inject
	private SessionBean userSession;
	@Inject
	private QuerySalesBean querySalesBean;
	private String testua;
	private List<Comment> komentarioak;

	@PostConstruct
	public void init() {
		kargatu();
	}
	
	private void kargatu() {
		if (querySalesBean.getAukeratua() == null) return;
		komentarioak = facadeBL.getComments(querySalesBean.getAukeratua().getSaleNumber());
	}

	public void gehitu() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (!userSession.isLoggedIn()) {
			ctx.addMessage(null, new FacesMessage("Komentatzeko saioa hasi behar duzu."));
			return;
		}
		if (querySalesBean.getAukeratua() == null) {
			ctx.addMessage(null, new FacesMessage("Ez da eskaintzarik aukeratu."));
			return;
		}
		try {
			Comment c = facadeBL.addComment(querySalesBean.getAukeratua().getSaleNumber(),userSession.getEmail(), testua);
			if (c == null) {
				ctx.addMessage(null, new FacesMessage("Ezin izan da komentarioa gorde."));
				return;
			}
			testua = "";
			kargatu();
		} catch (Exception e) {
			ctx.addMessage(null, new FacesMessage(e.getMessage() != null ? e.getMessage() : e.toString()));
		}
	}

	public String getTestua() { return testua; }
	public void setTestua(String testua) { this.testua = testua; }
	public List<Comment> getKomentarioak() { return komentarioak; }
}
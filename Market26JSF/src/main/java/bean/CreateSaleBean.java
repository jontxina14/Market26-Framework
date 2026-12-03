package bean;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import configuration.UtilDate;
import domain.Sale;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;

@Named("createSaleBean")
@RequestScoped
public class CreateSaleBean implements Serializable{

	private static final long serialVersionUID = 1L;

	BLFacade facadeBL = FacadeBean.getBusinessLogic();

	private String izenburua;
	private String deskribapena;
	private float prezioa;
	private String egoera;
	private Date data;
	private String mezua;
	private List<String> egoerak = new ArrayList<String>(Arrays.asList("Berria","Oso Ona","Egokia","Oso zaharra"));

	private Part argazkia;
	private boolean ok;

	@Inject
	private SessionBean userSession;

	public String sortu() {
		try {

			if(!userSession.isLoggedIn()) {
				ok = false;
				mezua = "Saio hasi behar duzu eskaintza sortzeko.";
				return null;
			}

			File img = null;
			if (argazkia != null && argazkia.getSize() > 0) {
				img = File.createTempFile("argazkia_", "_" + argazkia.getSubmittedFileName());
				try (InputStream in = argazkia.getInputStream()) {
					Files.copy(in, img.toPath(), StandardCopyOption.REPLACE_EXISTING);
				}
			}

			int numStatus = egoerak.indexOf(egoera);

			Sale s = facadeBL.createSale(izenburua, deskribapena, numStatus, prezioa, UtilDate.trim(data), userSession.getEmail(), img);
			if (s != null) {
				ok = true;
				mezua = "Produktua ondo sortu da. ";				
			}else {
				ok = false;
				mezua = "Ezin izan da produktua sortu.";
			}			
			return null;
		} catch (Exception e) {
			mezua = e.getMessage();
			return null;
		}
	}

	public String getIzenburua() { return izenburua; }
	public void setIzenburua(String izenburua) { this.izenburua = izenburua; }

	public String getDeskribapena() { return deskribapena; }
	public void setDeskribapena(String deskribapena) { this.deskribapena = deskribapena; }

	public float getPrezioa() { return prezioa; }
	public void setPrezioa(float prezioa) { this.prezioa = prezioa; }

	public String getEgoera() { return egoera; }
	public void setEgoera(String egoera) { this.egoera = egoera; }

	public Date getData() { return data; }
	public void setData(Date data) { this.data = data; }

	public Part getArgazkia() { return argazkia; }
	public void setArgazkia(Part argazkia) { this.argazkia = argazkia; }

	public String getMezua() { return mezua; }

	public List<String> getEgoerak() { return egoerak; }

	public boolean isOk() { return ok; }
}
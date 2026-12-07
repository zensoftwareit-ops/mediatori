package itsol.luna.core.utils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.InvalidPathException;
import java.net.URL;

import org.apache.struts2.ServletActionContext;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;

import itsol.luna.core.beans.Admin;
import itsol.luna.core.beans.Sale;
import itsol.luna.core.support.SessionSupport;

/** Risolve e impagina i loghi documentali mantenendo lo storico dei contratti. */
public final class PdfLogoSupport {
	public static final String OLD_GHISONI_LOGO = "logo_ghisoni.jpg";
	public static final String NEW_GHISONI_LOGO = "logo_ghisoni_new.jpg";

	private PdfLogoSupport() { }

	public static String currentLogoPath() throws Exception {
		return resourcePath(configuredLogo(SessionSupport.getAdmin()));
	}

	public static String contractLogoPath(Sale sale) throws Exception {
		if(sale == null || sale.getAdmin() == null) return null;
		Admin owner = sale.getAdmin();
		String stored = sale.getContractLogo();
		if((stored == null || stored.trim().isEmpty()) && isGhisoni(owner)) {
			return resourcePath(OLD_GHISONI_LOGO);
		}
		return resourcePath(logoForOwner(owner, stored));
	}

	public static String configuredLogo(Admin owner) {
		return owner == null ? null : logoForOwner(owner, owner.getDocumentLogo());
	}

	private static boolean isGhisoni(Admin owner) {
		return Long.valueOf(2L).equals(owner.getId());
	}

	private static String logoForOwner(Admin owner, String value) {
		String logo = safeFileName(value);
		if(!isGhisoni(owner) && (OLD_GHISONI_LOGO.equalsIgnoreCase(logo) || NEW_GHISONI_LOGO.equalsIgnoreCase(logo))) {
			return null;
		}
		return logo;
	}

	public static PdfPCell currentLogoCell(float maxWidth, float maxHeight) {
		PdfPCell cell = emptyLogoCell();
		try {
			Image logo = logoImage(currentLogoPath());
			if(logo == null) return cell;
			logo.scaleToFit(maxWidth, maxHeight);
			logo.setAlignment(Element.ALIGN_CENTER);
			cell.addElement(logo);
		} catch(Exception ignored) { }
		return cell;
	}

	public static void addCurrentLogo(Document document, float maxWidth, float maxHeight) {
		try {
			Image logo = logoImage(currentLogoPath());
			if(logo == null) return;
			logo.scaleToFit(maxWidth, maxHeight);
			logo.setAlignment(Element.ALIGN_CENTER);
			document.add(logo);
		} catch(Exception ignored) { }
	}

	public static Image logoImage(String path) throws Exception {
		return path == null ? null : Image.getInstance(path);
	}

	private static PdfPCell emptyLogoCell() {
		PdfPCell cell = new PdfPCell();
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setPadding(0f);
		return cell;
	}

	private static String resourcePath(String fileName) throws Exception {
		if(fileName == null) return null;
		URL resource = ServletActionContext.getServletContext().getResource("/images/" + fileName);
		if(resource == null) return null;
		Path path = Paths.get(resource.toURI());
		return path.toAbsolutePath().toString();
	}

	private static String safeFileName(String value) {
		if(value == null || value.trim().isEmpty()) return null;
		try {
			Path name = Paths.get(value.trim()).getFileName();
			if(name == null) return null;
			String fileName = name.toString();
			return fileName.matches("[A-Za-z0-9._-]+") && !fileName.equals(".") && !fileName.equals("..") ? fileName : null;
		} catch(InvalidPathException ex) {
			return null;
		}
	}
}

package com.example.ProyectoWebSpring.Controlador;

import com.example.ProyectoWebSpring.Modelo.Usuario;
import com.example.ProyectoWebSpring.Modelo.itemsCarrito;
import com.example.ProyectoWebSpring.Modelo.Producto;
import com.example.ProyectoWebSpring.Repositorio.ItemsCarritoRepositorio;
import com.example.ProyectoWebSpring.Repositorio.UsuarioRepositorio;
import com.example.ProyectoWebSpring.Repositorio.ProductoRepositorio;
import com.example.ProyectoWebSpring.Servicio.CarritoServicio;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CarritoControlador {

    @Autowired
    private CarritoServicio carritoService;

    @Autowired
    private ProductoRepositorio productoRepositorio;

    @Autowired
    private ItemsCarritoRepositorio itemsCarritoRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    private final Map<Long, List<itemsCarrito>> comprasRealizadas = new HashMap<>();



    // Muestra la página del carrito
    @GetMapping("/carrito")
    public String verCarrito(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("carrito", carritoService.getCarrito(session));
        model.addAttribute("total", carritoService.calcularTotal(session));
        return "carrito";
    }

    // Elimina un producto del carrito
    @GetMapping("/carrito/eliminar/{id}")
    public String eliminarDelCarrito(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        carritoService.removeProducto(id, session);
        return "redirect:/carrito";
    }

    // Simula el pago de los productos
    @GetMapping("/carrito/pagar")
    public String pagar(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null){
           return "redirect:/login";
        }

        //Guarda los datos del carrito antes de limpiarlo
        List<itemsCarrito> carritoFinal = carritoService.getCarrito(session);
        if (!carritoFinal.isEmpty() && usuario.getId() != null){
            comprasRealizadas.put(usuario.getId(), new ArrayList<>(carritoFinal));
        }
        carritoService.clearCarrito(session);
        return "compraConfirmacion";
    }

    @PostMapping("/carrito/agregar")
    public String agregarAlCarrito(@RequestParam Long productoId,
                                   @RequestParam int talla,
                                   @RequestParam(defaultValue = "1") int cantidad,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/login";
        }

        // Obtener producto desde la base de datos
        Producto producto = productoRepositorio.findById(productoId).orElse(null);
        if (producto == null) {
            redirectAttributes.addFlashAttribute("error", "El producto no existe o fue eliminado.");
            return "redirect:/";
        }

        // Obtener usuario persistente (con ID real)
        Usuario usuarioPersistente = usuarioRepositorio.findById(usuario.getId()).orElse(null);
        if (usuarioPersistente == null) {
            redirectAttributes.addFlashAttribute("error", "El usuario no existe en la base de datos.");
            return "redirect:/login";
        }

        try {
            carritoService.addProducto(producto, talla, session);

            itemsCarrito item = new itemsCarrito(producto, cantidad, talla);
            item.setUsuario(usuarioPersistente);
            item.setNombre(producto.getNombre());
            item.setPrecio(producto.getPrecio()*cantidad);

            itemsCarritoRepositorio.save(item);

            redirectAttributes.addFlashAttribute("productoAñadido", producto.getNombre());
        } catch (Exception e) {
            System.err.println("Error al guardar itemCarrito: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "No se pudo agregar el producto al carrito.");
        }

        return "redirect:/";
    }

    @GetMapping("/carrito/incrementar/{id}")
    public String incrementarCantidad(@PathVariable Long id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/login";
        }

        carritoService.incrementarCantidad(id, session);

        // Actualiza también la BD
        List<itemsCarrito> items = itemsCarritoRepositorio.findByProductoIdAndUsuarioId(id, usuario.getId());
        if (items != null && !items.isEmpty()) {
            for (itemsCarrito item : items) {
                item.setCantidad(item.getCantidad() + 1);
                item.setPrecio(item.getProducto().getPrecio() * item.getCantidad());
                itemsCarritoRepositorio.save(item);
            }
        }


        return "redirect:/carrito";
    }


    @GetMapping("/carrito/decrementar/{id}")
    public String decrementarCantidad(@PathVariable Long id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/login";
        }

        carritoService.decrementarCantidad(id, session);


        List<itemsCarrito> items = itemsCarritoRepositorio.findByProductoIdAndUsuarioId(id, usuario.getId());
        if (items != null && !items.isEmpty()) {
            for (itemsCarrito item : items) {
                if (item.getCantidad() > 1) {
                    item.setCantidad(item.getCantidad() - 1);
                    item.setPrecio(item.getProducto().getPrecio() * item.getCantidad());
                    itemsCarritoRepositorio.save(item);
                } else {
                    itemsCarritoRepositorio.delete(item);
                }
            }
        }


        return "redirect:/carrito";
    }

    private double calcularTotalLista(List<itemsCarrito> items){
        return items.stream()
                .mapToDouble(item -> item.getProducto().getPrecio() * item.getCantidad())
                .sum();
    }


    @GetMapping("/carrito/boleta")
    public void generarBoleta(HttpSession session, HttpServletResponse response){
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if(usuario == null || usuario.getId()==null || !comprasRealizadas.containsKey(usuario.getId())){
            return;
        }

        List<itemsCarrito> productosComprados = comprasRealizadas.get(usuario.getId());
        double totalCompra = calcularTotalLista(productosComprados);

        response.setContentType("application/pdf");
        String filename = "boleta_compra_"+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMssHHmmss"))+ ".pdf";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"" );

        try (OutputStream os = response.getOutputStream()){
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, os);
            document.open();

            Font fontTitle = new Font (Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.RED);
            Font fontHeader = new Font (Font.FontFamily.HELVETICA, 10, Font.BOLD);
            Font fontNormal = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
            Font fontTotal = new Font(Font.FontFamily.HELVETICA, 14,Font.BOLD, BaseColor.BLACK);

            Paragraph title = new Paragraph("Boleta de Ventas - Snaker MOD", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("Cliente: " + usuario.getUsername(), fontNormal));
            document.add(new Paragraph("Fecha de Compra: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), fontNormal));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Detallle de productos:",fontHeader));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4,1,1,2});

            table.addCell(new PdfPCell(new Paragraph("Producto", fontHeader)));
            table.addCell(new PdfPCell(new Paragraph("Talla", fontHeader)));
            table.addCell(new PdfPCell(new Paragraph("Cantidad", fontHeader)));
            table.addCell(new PdfPCell(new Paragraph("SubTotal", fontHeader)));

            for(itemsCarrito item: productosComprados){
                double subtotalItem = item.getProducto().getPrecio() * item.getCantidad();

                table.addCell(new PdfPCell(new Phrase(item.getProducto().getNombre(), fontNormal)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(item.getTalla()),fontNormal)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(item.getCantidad()),fontNormal)));


                String subtotalStr = String.format("$%.2f", subtotalItem);
                table.addCell(new PdfPCell(new Phrase(subtotalStr, fontNormal)));
            }

            document.add(table);
            document.add(Chunk.NEWLINE);

            Paragraph totalParagraph = new Paragraph(
                    "Total Pagado: "+ String.format("$%.2f", totalCompra),
                    fontTotal
            );
            totalParagraph.setAlignment(Element.ALIGN_RIGHT);
            document.add(totalParagraph);

            document.close();


            comprasRealizadas.remove(usuario.getId());

        } catch (Exception e){
            e.printStackTrace();
        }
    }

}

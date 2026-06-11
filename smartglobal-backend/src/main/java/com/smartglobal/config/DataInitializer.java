package com.smartglobal.config;

import com.smartglobal.model.ArticuloAyuda;
import com.smartglobal.model.CategoriaTicket;
import com.smartglobal.model.ContactoSoporte;
import com.smartglobal.model.Usuario;
import com.smartglobal.repository.ArticuloAyudaRepository;
import com.smartglobal.repository.ContactoSoporteRepository;
import com.smartglobal.service.CategoriaTicketService;
import com.smartglobal.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private CategoriaTicketService categoriaTicketService;

    @Override
    public void run(String... args) throws Exception {
        crearUsuariosIniciales();
        crearCategoriasIniciales();
        crearArticulosAyuda();
        crearContactoSoporte();
        System.out.println("✅ DATOS INICIALES CARGADOS EXITOSAMENTE");
    }

    @Autowired
    private ArticuloAyudaRepository articuloAyudaRepository;

    @Autowired
    private ContactoSoporteRepository contactoSoporteRepository;

    private void crearArticulosAyuda() {
        if (articuloAyudaRepository.count() == 0) {
            List<ArticuloAyuda> articulos = Arrays.asList(
                crearArticulo(
                    "Error al acceder al sistema de facturación",
                    "Si recibes un error 500 al acceder al módulo de facturación, sigue estos pasos:\n\n1. Limpia la caché del navegador\n2. Verifica tu conexión a internet\n3. Intenta acceder desde otro navegador\n4. Si persiste, contacta a soporte técnico",
                    "SOPORTE_TECNICO",
                    "error 500,facturación,acceso"
                ),
                crearArticulo(
                    "Problemas con reportes de inventario",
                    "Si los números en el reporte de inventario no coinciden:\n\n• Verifica la fecha del reporte\n• Confirma que todos los movimientos estén registrados\n• Revisa los filtros aplicados\n• Ejecuta el proceso de consolidación",
                    "SOFTWARE",
                    "inventario,reportes,números"
                ),
                crearArticulo(
                    "Configuración de permisos de usuario",
                    "Para solicitar permisos adicionales:\n\n1. Identifica el módulo específico\n2. Contacta a tu administrador\n3. Proporciona la justificación\n4. El proceso toma 24-48 horas hábiles",
                    "CUENTAS",
                    "permisos,acceso,usuarios"
                )
            );
            
            articulos.forEach(articuloAyudaRepository::save);
            System.out.println("📚 Artículos de ayuda creados");
        }
    }

    private ArticuloAyuda crearArticulo(String titulo, String contenido, String categoria, String etiquetas) {
        ArticuloAyuda articulo = new ArticuloAyuda();
        articulo.setTitulo(titulo);
        articulo.setContenido(contenido);
        articulo.setCategoria(categoria);
        articulo.setEtiquetas(etiquetas);
        articulo.setVecesUtil(0);
        articulo.setVecesVisitado(0);
        articulo.setActivo(true);
        return articulo;
    }

    private void crearContactoSoporte() {
        if (contactoSoporteRepository.count() == 0) {
            List<ContactoSoporte> contactos = Arrays.asList(
                crearContacto("TELEFONO", "+1-800-123-4567", "Soporte Telefónico 24/7", "Lunes a Domingo, 24 horas", 1),
                crearContacto("EMAIL", "soporte@smartglobal.com", "Soporte por Email", "Respuesta en 2 horas hábiles", 2),
                crearContacto("CHAT", "Chat en Vivo", "Soporte por Chat", "Lunes a Viernes, 8:00 AM - 6:00 PM", 3),
                crearContacto("DIRECCION", "Av. Principal 123, Ciudad", "Oficina Central", "Lunes a Viernes, 9:00 AM - 5:00 PM", 4)
            );
            
            contactos.forEach(contactoSoporteRepository::save);
            System.out.println("📞 Contactos de soporte creados");
        }
    }

    private ContactoSoporte crearContacto(String tipo, String valor, String descripcion, String horario, Integer prioridad) {
        ContactoSoporte contacto = new ContactoSoporte();
        contacto.setTipo(tipo);
        contacto.setValor(valor);
        contacto.setDescripcion(descripcion);
        contacto.setHorarioAtencion(horario);
        contacto.setPrioridad(prioridad);
        contacto.setActivo(true);
        return contacto;
    }




    
    private void crearUsuariosIniciales() {
        if (usuarioService.findAll().isEmpty()) {
            List<Usuario> usuarios = Arrays.asList(
                crearUsuario("admin@smartglobal.com", "admin123", "Administrador Principal", "AGENTE"),
                crearUsuario("superadmin@smartglobal.com", "super123", "Super Administrador", "AGENTE"),
                crearUsuario("agente1@smartglobal.com", "agente123", "Agente Soporte 1", "AGENTE"),
                crearUsuario("agente2@smartglobal.com", "agente123", "Agente Soporte 2", "AGENTE"),
                crearUsuario("usuario1@empresa.com", "user123", "Juan Pérez", "USER"),
                crearUsuario("usuario2@empresa.com", "user123", "María García", "USER")
            );
            
            usuarios.forEach(usuarioService::save);
            System.out.println("👥 Usuarios iniciales creados");
        } else {
            System.out.println("👥 Usuarios ya existen en la base de datos");
        }
    }
    
    private Usuario crearUsuario(String email, String password, String nombre, String rol) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPassword(password); // SIN encriptación
        usuario.setNombre(nombre);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuario;
    }
    
    private void crearCategoriasIniciales() {
        if (categoriaTicketService.findAll().isEmpty()) {
            List<CategoriaTicket> categorias = Arrays.asList(
                crearCategoria("SOPORTE_TECNICO", "Problemas técnicos y de software", "laptop", "#3498db"),
                crearCategoria("HARDWARE", "Problemas con equipos físicos", "desktop", "#e74c3c"),
                crearCategoria("SOFTWARE", "Solicitudes de software y licencias", "download", "#2ecc71"),
                crearCategoria("REDES", "Problemas de conectividad y red", "wifi", "#f39c12"),
                crearCategoria("CUENTAS", "Gestión de usuarios y accesos", "user", "#9b59b6")
            );
            
            categorias.forEach(categoriaTicketService::save);
            System.out.println("📁 Categorías iniciales creadas");
        } else {
            System.out.println("📁 Categorías ya existen en la base de datos");
        }
    }
    
    private CategoriaTicket crearCategoria(String nombre, String descripcion, String icono, String color) {
        CategoriaTicket categoria = new CategoriaTicket();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        categoria.setIcono(icono);
        categoria.setColor(color);
        categoria.setActiva(true);
        return categoria;
    }
}
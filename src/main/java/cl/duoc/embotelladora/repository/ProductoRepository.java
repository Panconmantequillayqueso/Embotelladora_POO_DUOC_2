package cl.duoc.embotelladora.repository;

import cl.duoc.embotelladora.Excepciones.ProductoDuplicadoException;
import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class ProductoRepository {
    private final Path archivo;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ProductoRepository(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
    }

    public ArrayList<Producto> listarProductos() throws IOException {
        ArrayList<Producto> productos = new ArrayList<>();
        for (JsonElement registro : leer()) {
            try {
                String tipo = registro.getAsJsonObject().get("tipo").getAsString();
                Class<? extends Producto> clase;
                switch (tipo) {
                    case "BebidaCarbonatada":
                        clase = BebidaCarbonatada.class;
                        break;
                    case "BebidaNatural":
                        clase = BebidaNatural.class;
                        break;
                    case "AguaEmbotellada":
                        clase = AguaEmbotellada.class;
                        break;
                    default:
                        throw new IOException("Tipo de producto desconocido: " + tipo);
                }
                productos.add(gson.fromJson(registro, clase));
            } catch (JsonParseException | IllegalStateException | NullPointerException error) {
                throw new IOException("Hay un registro inválido en el inventario.", error);
            }
        }
        return productos;
    }

    public synchronized void registrar(Producto producto) throws IOException, ProductoDuplicadoException {
        JsonArray registros = leer();
        for (JsonElement registro : registros) {
            JsonElement codigo = registro.getAsJsonObject().get("codigo");
            if (codigo != null && producto.getCodigo().equalsIgnoreCase(codigo.getAsString())) {
                throw new ProductoDuplicadoException(producto.getCodigo());
            }
        }

        com.google.gson.JsonObject registro = gson.toJsonTree(producto).getAsJsonObject();
        registro.addProperty("tipo", producto.getClass().getSimpleName());
        registros.add(registro);

        Files.createDirectories(archivo.getParent());
        Path temporal = Files.createTempFile(archivo.getParent(), "productos-", ".tmp");
        try {
            Files.writeString(temporal, gson.toJson(registros));
            Files.move(temporal, archivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private JsonArray leer() throws IOException {
        if (Files.notExists(archivo)) {
            return new JsonArray();
        }
        try (Reader reader = Files.newBufferedReader(archivo)) {
            JsonArray registros = gson.fromJson(reader, JsonArray.class);
            if (registros == null) {
                throw new IOException("El archivo de productos está vacío.");
            }
            for (JsonElement registro : registros) {
                if (!registro.isJsonObject()) {
                    throw new IOException("Hay un registro inválido en el inventario.");
                }
                JsonElement codigo = registro.getAsJsonObject().get("codigo");
                if (codigo == null || !codigo.isJsonPrimitive() || !codigo.getAsJsonPrimitive().isString()) {
                    throw new IOException("Hay un producto sin código válido en el inventario.");
                }
            }
            return registros;
        } catch (JsonParseException error) {
            throw new IOException("El archivo de productos no contiene JSON válido.", error);
        }
    }
}

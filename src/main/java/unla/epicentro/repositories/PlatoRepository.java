package unla.epicentro.repositories;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import unla.epicentro.entities.Plato;
import unla.epicentro.entities.UnidadDeVenta;

public interface PlatoRepository extends JpaRepository<Plato, Long> {

	@Query("""
			SELECT p FROM Plato p
			WHERE p.unidad = :unidad AND p.activo = true
			AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))
			AND (:precioMin IS NULL OR p.precio >= :precioMin)
			AND (:precioMax IS NULL OR p.precio <= :precioMax)
			ORDER BY p.nombre ASC
			""")
	List<Plato> buscarActivos(@Param("unidad") UnidadDeVenta unidad, @Param("nombre") String nombre,
			@Param("precioMin") BigDecimal precioMin, @Param("precioMax") BigDecimal precioMax);

	List<Plato> findByUnidadAndActivoTrueOrderByNombreAsc(UnidadDeVenta unidad);

	List<Plato> findByUnidadAndActivoFalseOrderByNombreAsc(UnidadDeVenta unidad);

	List<Plato> findByUnidadAndActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(
			UnidadDeVenta unidad,
			String nombre);

	Optional<Plato> findByIdAndUnidad(Long id, UnidadDeVenta unidad);

	// Para no repetir nombres entre los platos activos de una unidad
	boolean existsByUnidadAndActivoTrueAndNombreIgnoreCase(UnidadDeVenta unidad, String nombre);

	boolean existsByUnidadAndActivoTrueAndNombreIgnoreCaseAndIdNot(UnidadDeVenta unidad, String nombre, Long id);
}

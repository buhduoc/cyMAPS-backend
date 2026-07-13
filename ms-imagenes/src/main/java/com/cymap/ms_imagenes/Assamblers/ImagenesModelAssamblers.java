package com.cymap.ms_imagenes.Assamblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import com.cymap.ms_imagenes.controller.imagenesController;
import com.cymap.ms_imagenes.model.imagenesModel;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class ImagenesModelAssamblers
        implements RepresentationModelAssembler<
        imagenesModel,
        EntityModel<imagenesModel>> {

    @Override
    public EntityModel<imagenesModel> toModel(imagenesModel imagen) {

        return EntityModel.of(
                imagen,

                linkTo(
                        methodOn(imagenesController.class)
                                .buscarPorId(imagen.getId())
                ).withSelfRel(),

                linkTo(
                        methodOn(imagenesController.class)
                                .buscarPorRutaId(imagen.getRutaId())
                ).withRel("imagenes-ruta"),

                linkTo(
                        methodOn(imagenesController.class)
                                .listar()
                ).withRel("imagenes")
        );
    }
}

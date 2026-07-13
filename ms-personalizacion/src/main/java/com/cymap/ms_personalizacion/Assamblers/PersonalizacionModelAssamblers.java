package com.cymap.ms_personalizacion.Assamblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import com.cymap.ms_personalizacion.controller.personalizacionController;
import com.cymap.ms_personalizacion.model.personalizacionModel;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class PersonalizacionModelAssamblers
        implements RepresentationModelAssembler<
        personalizacionModel,
        EntityModel<personalizacionModel>> {

    @Override
    public EntityModel<personalizacionModel> toModel(
            personalizacionModel personalizacion) {

        return EntityModel.of(
                personalizacion,

                linkTo(
                        methodOn(personalizacionController.class)
                                .obtenerPorId(
                                        personalizacion.getId()
                                )
                ).withSelfRel(),

                linkTo(
                        methodOn(personalizacionController.class)
                                .buscarPorUsuarioId(
                                        personalizacion.getUsuarioId()
                                )
                ).withRel("personalizacion-usuario"),

                linkTo(
                        methodOn(personalizacionController.class)
                                .listar()
                ).withRel("personalizaciones")
        );
    }
}
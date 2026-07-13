package com.cymap.ms_historial.Assamblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import com.cymap.ms_historial.controller.historialController;
import com.cymap.ms_historial.model.historialModel;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class HistorialModelAssamblers
        implements RepresentationModelAssembler<
        historialModel,
        EntityModel<historialModel>> {

    @Override
    public EntityModel<historialModel> toModel(historialModel historial) {

        return EntityModel.of(
                historial,

                linkTo(
                        methodOn(historialController.class)
                                .buscarPorId(historial.getId())
                ).withSelfRel(),

                linkTo(
                        methodOn(historialController.class)
                                .buscarPorUsuarioId(historial.getUsuarioId())
                ).withRel("historial-usuario"),

                linkTo(
                        methodOn(historialController.class)
                                .listar()
                ).withRel("historiales")
        );
    }
}

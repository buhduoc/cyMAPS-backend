package com.cymap.ms_mapas.Assamblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import com.cymap.ms_mapas.controller.mapasController;
import com.cymap.ms_mapas.model.mapasModel;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class MapasModelAssamblers
        implements RepresentationModelAssembler<
        mapasModel,
        EntityModel<mapasModel>> {

    @Override
    public EntityModel<mapasModel> toModel(mapasModel mapa) {

        return EntityModel.of(
                mapa,

                linkTo(
                        methodOn(mapasController.class)
                                .buscarPorId(mapa.getId())
                ).withSelfRel(),

                linkTo(
                        methodOn(mapasController.class)
                                .listar()
                ).withRel("mapas")
        );
    }
}

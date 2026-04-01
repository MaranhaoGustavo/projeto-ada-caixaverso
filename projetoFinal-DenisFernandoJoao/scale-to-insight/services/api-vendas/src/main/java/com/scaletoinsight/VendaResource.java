package com.scaletoinsight;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.List;

@Path("/vendas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VendaResource {

    @Inject
    S3Service s3Service;

    @GET
    public List<Venda> listar() {
        return Venda.listAll();
    }

    @POST
    @Path("/venda")
    @Transactional
    public Response criar(VendaRequest req) {
        Venda venda = new Venda();
        venda.produto = req.produto();
        venda.valor = req.valor();
        venda.quantidade = req.quantidade();
        venda.criadoEm = LocalDateTime.now();
        venda.persist();

        s3Service.upload(venda);

        return Response.status(Response.Status.CREATED).entity(venda).build();
    }
}

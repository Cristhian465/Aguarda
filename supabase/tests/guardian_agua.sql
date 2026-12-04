-- Familias ficticias de prueba; toda la transacción se revierte.
begin;
do $$
declare
    hogar uuid := gen_random_uuid();
    nuevo uuid := gen_random_uuid();
    ana uuid := gen_random_uuid();
    luis uuid := gen_random_uuid();
    doc jsonb;
    filas jsonb;
    codigo text;
begin
    perform public.familia_crear(hogar,ana,'Ana',null);
    codigo := public.familia_invitar(hogar,ana)->>'codigo';
    perform public.familia_unirse(codigo,luis,'Luis');
    doc := jsonb_build_array(jsonb_build_object('mision','GRIFO','fecha',current_date,'revision',1,'activo',true),
        jsonb_build_object('mision','PLAN','fecha',current_date,'revision',1,'activo',true));
    perform public.guardian_tablero(hogar,ana,doc);
    perform public.guardian_tablero(hogar,ana,doc);
    filas := public.guardian_tablero(hogar,luis,doc)->'aportes';
    if jsonb_array_length(filas)<>3 then raise exception 'Falló la deduplicación'; end if;
    doc := jsonb_build_array(jsonb_build_object('mision','GRIFO','fecha',current_date,'revision',2,'activo',false));
    filas := public.guardian_tablero(hogar,ana,doc)->'aportes';
    if (select count(*) from jsonb_array_elements(filas) f where (f->>'activo')::boolean)<>2 then
        raise exception 'Falló la corrección';
    end if;
    perform public.guardian_sensor(hogar,ana,'12345','ficticia');
    if public.guardian_sensor(hogar,luis,null,null)->>'canal' is distinct from '12345' then
        raise exception 'El segundo teléfono no recibió el sensor';
    end if;
    perform public.familia_reiniciar(hogar,nuevo,ana,'Ana');
    if jsonb_array_length(public.guardian_tablero(nuevo,ana,'[]')->'aportes')<>3 then raise exception 'Se perdió el historial'; end if;
    if public.guardian_sensor(nuevo,ana,null,null)->>'canal' is distinct from '12345' then
        raise exception 'Se perdió el sensor al rotar el secreto';
    end if;
    if has_table_privilege('anon','public.guardian_aporte','SELECT') then
        raise exception 'Acceso directo inesperado';
    end if;
    select jsonb_agg(jsonb_build_object('mision','GRIFO','fecha',current_date-i,'revision',1,'activo',true))
        into doc from generate_series(1,20) as i;
    if (public.guardian_tablero(nuevo,ana,doc)->>'etapa')::integer<>1 then raise exception 'Falta el desbloqueo'; end if;
    select jsonb_agg(jsonb_build_object('mision','GRIFO','fecha',current_date-i,'revision',2,'activo',false))
        into doc from generate_series(1,20) as i;
    if (public.guardian_tablero(nuevo,ana,doc)->>'etapa')::integer<>1 then raise exception 'Se perdió el desbloqueo'; end if;
    begin
        perform public.guardian_tablero(nuevo,luis,'[]');
        raise exception 'Se admitió al miembro expulsado';
    exception when sqlstate 'AF001' then null;
    end;
end $$;
rollback;

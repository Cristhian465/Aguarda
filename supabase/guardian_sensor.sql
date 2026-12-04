-- La familia comparte una configuración de lectura de ThingSpeak.
-- En la tabla principal se guarda como parte del perfil de hardware del hogar.
alter table public.familia_hogar add column if not exists sensor_guardian jsonb;
create or replace function public.guardian_sensor(p_secreto uuid, p_miembro uuid, p_canal text, p_lectura text)
returns jsonb language plpgsql security definer set search_path='' as $$
declare h text := public.familia_hash(p_secreto);
begin
    perform public.familia_exigir_miembro(h,p_miembro);
    if p_canal is not null then
        if p_canal !~ '^[1-9][0-9]{0,8}$' or coalesce(p_lectura,'') !~ '^[A-Za-z0-9]{0,32}$' then
            raise exception 'Configuración de sensor inválida';
        end if;
        update public.familia_hogar set sensor_guardian=jsonb_build_object('canal',p_canal,'lectura',coalesce(p_lectura,'')) where familia_hash=h;
    end if;
    return coalesce((select sensor_guardian from public.familia_hogar where familia_hash=h),'{}'::jsonb);
end $$;
revoke all on function public.guardian_sensor(uuid,uuid,text,text) from public, authenticated;
grant execute on function public.guardian_sensor(uuid,uuid,text,text) to anon;
notify pgrst, 'reload schema';

create or replace function public.familia_reiniciar(
    p_secreto uuid, p_nuevo uuid, p_miembro uuid, p_apodo text
) returns void
language plpgsql security definer set search_path = ''
as $$
declare
    v_hash  text := public.familia_hash(p_secreto);
    v_nuevo text := public.familia_hash(p_nuevo);
begin
    perform public.familia_exigir_miembro(v_hash, p_miembro);
    insert into public.familia_hogar (familia_hash, perfil, sensor_guardian)
    select v_nuevo, perfil, sensor_guardian from public.familia_hogar where familia_hash = v_hash;
    update public.guardian_aporte set hogar = v_nuevo where hogar = v_hash;
    update public.familia_evento set familia_hash = v_nuevo where familia_hash = v_hash;
    insert into public.familia_miembro (familia_hash, miembro_id, apodo) values (v_nuevo, p_miembro, btrim(p_apodo));
    delete from public.familia_hogar where familia_hash = v_hash;
end;
$$;
notify pgrst, 'reload schema';

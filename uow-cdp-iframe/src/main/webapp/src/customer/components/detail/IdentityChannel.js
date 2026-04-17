import { service } from '@convertlab/ui-common';
import React, { useEffect, useState } from 'react';
import { useIdentityList, IdentityTable } from '../../../membership/components/IdentityChannel';
const MetaService = service.meta.meta;

export default function IdentityChannel({ touchPoints, pubs, rights, id }) {
  const [identityMd5Map, setIdentityMd5Map] = useState();
  const [identityList] = useIdentityList({
    id,
    pubs,
    rights,
    identityMd5Map,
    touchPoints,
  });

  async function getIdentityMap() {
    const { rows: identityMd5Map } = await MetaService.identityMd5.getCustomerIdentityMd5({
      customerId: id,
    });
    setIdentityMd5Map(identityMd5Map);
  }

  useEffect(() => {
    getIdentityMap();
  }, [id]);

  return <IdentityTable identityList={identityMd5Map ? identityList : []} />;
}

package ir.helpdesk.account.tenant.service;

import ir.helpdesk.account.common.TenantContextHelper;
import ir.helpdesk.account.tenant.entity.Tenant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantService {
    private final TenantRepository tenantRepository;

    @Transactional(readOnly = true)
    public Tenant getCurrentTenant() {
        return tenantRepository.getReferenceById(TenantContextHelper.getCurrentContext().id());
    }
}

package com.group.four.aimsbackend.service;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.entity.*;
import com.group.four.aimsbackend.exception.*;
import com.group.four.aimsbackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final BookRepository bookRepository;
    private final CDRepository cdRepository;
    private final DVDRepository dvdRepository;
    private final NewspaperRepository newspaperRepository;
    private final ProductHistoryRepository historyRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public ProductResponseDTO createProduct(ProductDTO productDTO, String createdBy) {
        // Validate barcode uniqueness
        if (productRepository.existsByBarcode(productDTO.getBarcode())) {
            throw new DuplicateResourceException("Product with barcode already exists: " + productDTO.getBarcode());
        }

        // Validate price range
        validatePrice(productDTO.getOriginalValue(), productDTO.getCurrentPrice());

        Product product;

        // Create product based on type
        switch (productDTO.getProductType().toLowerCase()) {
            case "book":
                product = createBook((BookDTO) productDTO);
                break;
            case "cd":
                product = createCD((CDDTO) productDTO);
                break;
            case "dvd":
                product = createDVD((DVDDTO) productDTO);
                break;
            case "newspaper":
                product = createNewspaper((NewspaperDTO) productDTO);
                break;
            default:
                throw new BadRequestException("Invalid product type: " + productDTO.getProductType());
        }

        product.setCreatedBy(createdBy);
        Product savedProduct = productRepository.save(product);

        // Save history
        ProductHistory history = ProductHistory.createAddHistory(savedProduct, createdBy);
        historyRepository.save(history);

        return modelMapper.map(savedProduct, ProductResponseDTO.class);
    }

    private Book createBook(BookDTO dto) {
        Book book = new Book();
        mapCommonFields(dto, book);
        book.setAuthors(dto.getAuthors());
        book.setCoverType(dto.getCoverType());
        book.setPublisher(dto.getPublisher());
        book.setPublicationDate(dto.getPublicationDate());
        book.setNumberOfPages(dto.getNumberOfPages());
        book.setLanguage(dto.getLanguage());
        book.setGenre(dto.getGenre());
        return book;
    }

    private CD createCD(CDDTO dto) {
        CD cd = new CD();
        mapCommonFields(dto, cd);
        cd.setArtists(dto.getArtists());
        cd.setRecordLabel(dto.getRecordLabel());
        cd.setGenre(dto.getGenre());
        cd.setReleaseDate(dto.getReleaseDate());

        // Add tracks
        if (dto.getTracks() != null) {
            dto.getTracks().forEach(trackDTO -> {
                Track track = modelMapper.map(trackDTO, Track.class);
                cd.addTrack(track);
            });
        }
        return cd;
    }

    private DVD createDVD(DVDDTO dto) {
        DVD dvd = new DVD();
        mapCommonFields(dto, dvd);
        dvd.setDiscType(dto.getDiscType());
        dvd.setDirector(dto.getDirector());
        dvd.setRuntime(dto.getRuntime());
        dvd.setStudio(dto.getStudio());
        dvd.setLanguage(dto.getLanguage());
        dvd.setSubtitles(dto.getSubtitles());
        dvd.setReleaseDate(dto.getReleaseDate());
        dvd.setGenre(dto.getGenre());
        return dvd;
    }

    private Newspaper createNewspaper(NewspaperDTO dto) {
        Newspaper newspaper = new Newspaper();
        mapCommonFields(dto, newspaper);
        newspaper.setEditorInChief(dto.getEditorInChief());
        newspaper.setPublisher(dto.getPublisher());
        newspaper.setPublicationDate(dto.getPublicationDate());
        newspaper.setIssueNumber(dto.getIssueNumber());
        newspaper.setPublicationFrequency(dto.getPublicationFrequency());
        newspaper.setIssn(dto.getIssn());
        newspaper.setLanguage(dto.getLanguage());
        newspaper.setSections(dto.getSections());
        return newspaper;
    }

    private void mapCommonFields(ProductDTO dto, Product product) {
        product.setBarcode(dto.getBarcode());
        product.setTitle(dto.getTitle());
        product.setCategory(dto.getCategory());
        product.setDescription(dto.getDescription());
        product.setIsNew(dto.getIsNew());
        product.setPrimaryColor(dto.getPrimaryColor());
        product.setReturnCondition(dto.getReturnCondition());
        product.setHeight(dto.getHeight());
        product.setWidth(dto.getWidth());
        product.setLength(dto.getLength());
        product.setWeight(dto.getWeight());
        product.setOriginalValue(dto.getOriginalValue());
        product.setCurrentPrice(dto.getCurrentPrice());
        product.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);
        product.setStatus(ProductStatus.ACTIVE);
    }

    private void validatePrice(BigDecimal originalValue, BigDecimal currentPrice) {
        BigDecimal minPrice = originalValue.multiply(BigDecimal.valueOf(0.30));
        BigDecimal maxPrice = originalValue.multiply(BigDecimal.valueOf(1.50));

        if (currentPrice.compareTo(minPrice) < 0 || currentPrice.compareTo(maxPrice) > 0) {
            throw new InvalidPriceException(
                    "Price must be between 30% and 150% of original value. " +
                            "Valid range: " + minPrice + " - " + maxPrice
            );
        }
    }

    public ProductResponseDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return modelMapper.map(product, ProductResponseDTO.class);
    }

    public Page<ProductResponseDTO> searchProducts(ProductSearchDTO searchDTO) {
        Pageable pageable = PageRequest.of(
                searchDTO.getPage(),
                searchDTO.getSize(),
                Sort.by(Sort.Direction.fromString(searchDTO.getSortDirection()), searchDTO.getSortBy())
        );

        Page<Product> products;

        if (searchDTO.getKeyword() != null && searchDTO.getMinPrice() != null && searchDTO.getMaxPrice() != null) {
            products = productRepository.searchByKeywordAndPriceRange(
                    searchDTO.getKeyword(),
                    searchDTO.getMinPrice(),
                    searchDTO.getMaxPrice(),
                    pageable
            );
        } else if (searchDTO.getKeyword() != null) {
            products = productRepository.searchByTitleOrCategory(searchDTO.getKeyword(), pageable);
        } else if (searchDTO.getMinPrice() != null && searchDTO.getMaxPrice() != null) {
            products = productRepository.findByPriceRange(searchDTO.getMinPrice(), searchDTO.getMaxPrice(), pageable);
        } else if (searchDTO.getCategory() != null) {
            products = productRepository.findByCategory(searchDTO.getCategory(), pageable);
        } else {
            products = productRepository.findByStatus(ProductStatus.ACTIVE, pageable);
        }

        return products.map(product -> modelMapper.map(product, ProductResponseDTO.class));
    }

    public List<ProductResponseDTO> getRandomProducts(int count) {
        Pageable pageable = PageRequest.of(0, count);
        List<Product> products = productRepository.findRandomActiveProducts(pageable);
        return products.stream()
                .map(product -> modelMapper.map(product, ProductResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductDTO productDTO, String updatedBy) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        String oldValue = product.toString();

        // Update common fields
        if (productDTO.getTitle() != null) product.setTitle(productDTO.getTitle());
        if (productDTO.getDescription() != null) product.setDescription(productDTO.getDescription());
        if (productDTO.getCurrentPrice() != null) {
            validatePrice(product.getOriginalValue(), productDTO.getCurrentPrice());
            product.setCurrentPrice(productDTO.getCurrentPrice());
        }

        product.setUpdatedBy(updatedBy);
        Product updatedProduct = productRepository.save(product);

        // Save history
        ProductHistory history = ProductHistory.createUpdateHistory(updatedProduct, updatedBy, oldValue, updatedProduct.toString());
        historyRepository.save(history);

        return modelMapper.map(updatedProduct, ProductResponseDTO.class);
    }

    @Transactional
    public void deleteProduct(Long id, String deletedBy) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        // Check if can delete
        if (!product.canDelete()) {
            throw new ProductDeletionException("Cannot delete product with non-zero stock. Current stock: " + product.getQuantity());
        }

        // Check daily deletion limit
        Long deletedToday = productRepository.countDeactivatedProductsTodayByUser(deletedBy);
        if (deletedToday >= 20) {
            throw new ProductDeletionException("Daily deletion limit reached (20 products per day)");
        }

        // Deactivate instead of delete
        product.deactivate();
        productRepository.save(product);

        // Save history
        ProductHistory history = ProductHistory.createDeleteHistory(product, deletedBy);
        historyRepository.save(history);
    }

    @Transactional
    public void deleteProducts(List<Long> ids, String deletedBy) {
        if (ids.size() > 10) {
            throw new ProductDeletionException("Cannot delete more than 10 products at once");
        }

        for (Long id : ids) {
            deleteProduct(id, deletedBy);
        }
    }

    @Transactional
    public void adjustStock(StockAdjustmentDTO adjustmentDTO, String adjustedBy) {
        Product product = productRepository.findById(adjustmentDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", adjustmentDTO.getProductId()));

        product.adjustQuantity(adjustmentDTO.getAdjustmentQuantity(), adjustmentDTO.getReason());
        productRepository.save(product);

        // Save history
        ProductHistory history = ProductHistory.createStockAdjustmentHistory(
                product,
                adjustedBy,
                adjustmentDTO.getAdjustmentQuantity(),
                adjustmentDTO.getReason()
        );
        historyRepository.save(history);
    }

    public List<ProductHistory> getProductHistory(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return historyRepository.findByProductOrderByActionDateDesc(product);
    }
}

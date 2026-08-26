import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Set;

public final class UserDetailsJsonCodec {
    private final ObjectMapper m_objectMapper;

    public UserDetailsJsonCodec(ObjectMapper objectMapper) {
        this.m_objectMapper = objectMapper;
    }

    public String toJson(UserDetails userDetails)
            throws JsonProcessingException {
        ObjectNode json = m_objectMapper.createObjectNode();

        json.put("name", userDetails.name());
        json.put("age", userDetails.age());

        return m_objectMapper.writeValueAsString(json);
    }

    public UserDetails fromJson(String json)
            throws JsonProcessingException {
        JsonNode jsonNode = m_objectMapper.readTree(json);

        String name = requireText(jsonNode, "name");
        int age = requireInt(jsonNode, "age");

        rejectUnknownFields(jsonNode, Set.of("name", "age"));

        return new UserDetails(name, age);
    }

    private static String requireText(JsonNode json, String fieldName) {
        JsonNode value = json.required(fieldName);

        if (!value.isTextual()) {
            throw new IllegalArgumentException(
                fieldName + " must be text."
            );
        }

        return value.textValue();
    }

    private static int requireInt(JsonNode json, String fieldName) {
        JsonNode value = json.required(fieldName);

        if (!value.canConvertToInt()) {
            throw new IllegalArgumentException(
                fieldName + " must be an integer."
            );
        }

        return value.intValue();
    }

    private static void rejectUnknownFields(
            JsonNode json,
            Set<String> allowedFields
    ) {
        json.fieldNames().forEachRemaining(fieldName -> {
            if (!allowedFields.contains(fieldName)) {
                throw new IllegalArgumentException(
                    "Unknown field: " + fieldName
                );
            }
        });
    }
}
